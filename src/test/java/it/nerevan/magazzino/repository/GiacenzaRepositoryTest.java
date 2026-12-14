package it.nerevan.magazzino.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;

import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import it.nerevan.magazzino.TestcontainersConfiguration;
import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.model.Giacenza;
import it.nerevan.magazzino.model.Magazzino;
import it.nerevan.magazzino.model.Ubicazione;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class GiacenzaRepositoryTest {

    @Autowired
    private GiacenzaRepository giacenzaRepository;

    @Autowired
    private UbicazioneRepository ubicazioneRepository;

    @Autowired
    private MagazzinoRepository magazzinoRepository;

    @Autowired
    private ArticoloRepository articoloRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Magazzino centrale;
    private Ubicazione centraleA0101;
    private Ubicazione centraleA0102;
    private Ubicazione esternoA0101;
    private Articolo articolo;

    @BeforeEach
    void preparaDati() {
        // magazzini e ubicazioni arrivano dalla migrazione V3
        centrale = magazzinoRepository.findByCodice("MAG01").orElseThrow();
        centraleA0101 = ubicazione("MAG01", "A", "01", "01");
        centraleA0102 = ubicazione("MAG01", "A", "01", "02");
        esternoA0101 = ubicazione("MAG02", "A", "01", "01");

        articolo = articoloRepository.save(new Articolo("TST-GIAC-1", "Articolo di test", "PZ",
                new BigDecimal("1.00"), categoriaRepository.findByCodice("GEN").orElseThrow()));
    }

    private Ubicazione ubicazione(String magazzino, String corsia, String colonna, String piano) {
        return ubicazioneRepository
                .findByMagazzinoCodiceAndCorsiaAndColonnaAndPiano(magazzino, corsia, colonna, piano)
                .orElseThrow();
    }

    @Test
    void ubicazioneHaEtichettaCalcolataEMagazzino() {
        assertThat(centraleA0102.getCodice()).isEqualTo("A-01-02");
        assertThat(centraleA0102.getMagazzino().getCodice()).isEqualTo("MAG01");
    }

    @Test
    void stessaPosizioneInUnAltroMagazzinoEAmmessa() {
        // A-01-01 esiste sia in MAG01 che in MAG02: sono due ubicazioni diverse
        assertThat(esternoA0101.getId()).isNotEqualTo(centraleA0101.getId());
        assertThat(esternoA0101.getMagazzino().getCodice()).isEqualTo("MAG02");
    }

    @Test
    void stessaPosizioneNelloStessoMagazzinoVieneRifiutata() {
        Ubicazione doppione = new Ubicazione(centrale, "A", "01", "01");

        assertThatThrownBy(() -> ubicazioneRepository.saveAndFlush(doppione))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void unaSolaGiacenzaPerArticoloEUbicazione() {
        giacenzaRepository.saveAndFlush(new Giacenza(articolo, centraleA0101, new BigDecimal("10")));

        Giacenza doppione = new Giacenza(articolo, centraleA0101, new BigDecimal("5"));
        assertThatThrownBy(() -> giacenzaRepository.saveAndFlush(doppione))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void quantitaNegativaVieneRifiutataDalDatabase() {
        Giacenza negativa = new Giacenza(articolo, centraleA0101, new BigDecimal("-1"));

        assertThatThrownBy(() -> giacenzaRepository.saveAndFlush(negativa))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void trovaPerArticoloCaricaUbicazioniEMagazziniInOrdine() {
        // salvo in ordine "sparso"
        giacenzaRepository.save(new Giacenza(articolo, esternoA0101, new BigDecimal("3")));
        giacenzaRepository.save(new Giacenza(articolo, centraleA0102, new BigDecimal("2")));
        giacenzaRepository.save(new Giacenza(articolo, centraleA0101, new BigDecimal("1")));
        entityManager.flush();
        entityManager.clear(); // svuoto la cache: la query deve rileggere tutto dal DB

        List<Giacenza> giacenze = giacenzaRepository.trovaPerArticolo(articolo.getId());

        assertThat(giacenze)
                .extracting(g -> g.getUbicazione().getMagazzino().getCodice() + " " + g.getUbicazione().getCodice())
                .containsExactly("MAG01 A-01-01", "MAG01 A-01-02", "MAG02 A-01-01");
        // grazie al JOIN FETCH ubicazione e magazzino sono già caricati (niente N+1)
        Giacenza prima = giacenze.get(0);
        assertThat(Hibernate.isInitialized(prima.getUbicazione())).isTrue();
        assertThat(Hibernate.isInitialized(prima.getUbicazione().getMagazzino())).isTrue();
    }

    @Test
    void totalePerArticoloSommaTutteLeUbicazioni() {
        giacenzaRepository.save(new Giacenza(articolo, centraleA0101, new BigDecimal("10.5")));
        giacenzaRepository.save(new Giacenza(articolo, esternoA0101, new BigDecimal("4")));
        entityManager.flush();

        assertThat(giacenzaRepository.totalePerArticolo(articolo.getId())).isEqualByComparingTo("14.5");
    }

    @Test
    void totalePerArticoloSenzaGiacenzeEZero() {
        assertThat(giacenzaRepository.totalePerArticolo(articolo.getId())).isEqualByComparingTo("0");
    }
}