package it.nerevan.magazzino.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import it.nerevan.magazzino.TestcontainersConfiguration;
import it.nerevan.magazzino.dto.GiacenzeArticoloResponse;
import it.nerevan.magazzino.exception.ArticoloNonTrovatoException;
import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.model.Giacenza;
import it.nerevan.magazzino.model.Ubicazione;
import it.nerevan.magazzino.repository.ArticoloRepository;
import it.nerevan.magazzino.repository.CategoriaRepository;
import it.nerevan.magazzino.repository.GiacenzaRepository;
import it.nerevan.magazzino.repository.UbicazioneRepository;

/**
 * Qui basta la sola lettura, quindi possiamo tornare al comodo @Transactional
 * sul test: alla fine di ogni test, rollback e DB pulito.
 */
@SpringBootTest
@Transactional
@Import(TestcontainersConfiguration.class)
class GiacenzaServiceTest {

    @Autowired
    private GiacenzaService service;

    @Autowired
    private GiacenzaRepository giacenzaRepository;

    @Autowired
    private ArticoloRepository articoloRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UbicazioneRepository ubicazioneRepository;

    private Ubicazione ubicazione(String magazzino, String piano) {
        return ubicazioneRepository
                .findByMagazzinoCodiceAndCorsiaAndColonnaAndPiano(magazzino, "A", "01", piano)
                .orElseThrow();
    }

    @Test
    void mostraLeUbicazioniPieneInOrdineConIlTotale() {
        Articolo articolo = articoloRepository.save(new Articolo("TST-GSRV", "Articolo test", "PZ",
                new BigDecimal("1.00"), categoriaRepository.findByCodice("GEN").orElseThrow()));
        giacenzaRepository.save(new Giacenza(articolo, ubicazione("MAG02", "01"), new BigDecimal("4")));
        giacenzaRepository.save(new Giacenza(articolo, ubicazione("MAG01", "02"), new BigDecimal("6")));
        giacenzaRepository.save(new Giacenza(articolo, ubicazione("MAG01", "01"), BigDecimal.ZERO)); // svuotata

        GiacenzeArticoloResponse risposta = service.giacenzePerArticolo(articolo.getId());

        assertThat(risposta.codiceArticolo()).isEqualTo("TST-GSRV");
        assertThat(risposta.totale()).isEqualByComparingTo("10");
        assertThat(risposta.ubicazioni())
                .extracting(r -> r.magazzino() + " " + r.ubicazione())
                .containsExactly("MAG01 A-01-02", "MAG02 A-01-01");   // la riga a zero non c'è
    }

    @Test
    void articoloInesistenteVieneSegnalato() {
        assertThatThrownBy(() -> service.giacenzePerArticolo(999_999L))
                .isInstanceOf(ArticoloNonTrovatoException.class);
    }
}