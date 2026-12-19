package it.nerevan.magazzino.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import it.nerevan.magazzino.TestcontainersConfiguration;
import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.model.Movimento;
import it.nerevan.magazzino.model.TipoMovimento;
import it.nerevan.magazzino.model.Ubicazione;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class MovimentoRepositoryTest {

    @Autowired
    private MovimentoRepository movimentoRepository;

    @Autowired
    private UbicazioneRepository ubicazioneRepository;

    @Autowired
    private ArticoloRepository articoloRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    private Articolo articolo;
    private Ubicazione a0101;
    private Ubicazione a0102;

    @BeforeEach
    void preparaDati() {
        a0101 = ubicazioneRepository.findByMagazzinoCodiceAndCorsiaAndColonnaAndPiano("MAG01", "A", "01", "01").orElseThrow();
        a0102 = ubicazioneRepository.findByMagazzinoCodiceAndCorsiaAndColonnaAndPiano("MAG01", "A", "01", "02").orElseThrow();
        articolo = articoloRepository.save(new Articolo("TST-MOV-1", "Articolo di test", "PZ",
                new BigDecimal("1.00"), categoriaRepository.findByCodice("GEN").orElseThrow()));
    }

    @Test
    void salvaUnTrasferimentoConTipoComeTesto() {
        Movimento salvato = movimentoRepository.saveAndFlush(
                Movimento.trasferimento(articolo, a0101, a0102, new BigDecimal("3"), "Riordino corsia A"));

        assertThat(salvato.getId()).isNotNull();
        assertThat(salvato.getTipo()).isEqualTo(TipoMovimento.TRASFERIMENTO);
        assertThat(salvato.getDataOra()).isNotNull();
    }

    @Test
    void trasferimentoVersoLaStessaUbicazioneVieneRifiutatoDalDatabase() {
        Movimento sbagliato = Movimento.trasferimento(articolo, a0101, a0101, new BigDecimal("3"), null);

        assertThatThrownBy(() -> movimentoRepository.saveAndFlush(sbagliato))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void quantitaZeroVieneRifiutataDalDatabase() {
        Movimento sbagliato = Movimento.carico(articolo, a0101, BigDecimal.ZERO, null);

        assertThatThrownBy(() -> movimentoRepository.saveAndFlush(sbagliato))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
