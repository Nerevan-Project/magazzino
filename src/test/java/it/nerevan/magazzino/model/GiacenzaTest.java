package it.nerevan.magazzino.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.nerevan.magazzino.exception.GiacenzaInsufficienteException;

/**
 * Test JUnit "puro": niente Spring, niente DB, niente Docker.
 * Proviamo solo la regola di business dentro l'entità.
 */
class GiacenzaTest {

    private Giacenza giacenza;

    @BeforeEach
    void prepara() {
        Magazzino centrale = new Magazzino("MAG01", "Magazzino centrale");
        Ubicazione ubicazione = new Ubicazione(centrale, "A", "01", "02");
        Articolo articolo = new Articolo("VITE-M6", "Vite M6", "PZ", new BigDecimal("0.10"), null);
        giacenza = new Giacenza(articolo, ubicazione, new BigDecimal("10"));
    }

    @Test
    void caricaAumentaLaQuantita() {
        giacenza.carica(new BigDecimal("2.5"));

        assertThat(giacenza.getQuantita()).isEqualByComparingTo("12.5");
    }

    @Test
    void scaricaDiminuisceLaQuantita() {
        giacenza.scarica(new BigDecimal("4"));

        assertThat(giacenza.getQuantita()).isEqualByComparingTo("6");
    }

    @Test
    void scaricaTuttoPortaAZero() {
        giacenza.scarica(new BigDecimal("10"));

        assertThat(giacenza.getQuantita()).isEqualByComparingTo("0");
    }

    @Test
    void scaricaPiuDelDisponibileVieneRifiutatoELaQuantitaNonCambia() {
        assertThatThrownBy(() -> giacenza.scarica(new BigDecimal("10.001")))
                .isInstanceOf(GiacenzaInsufficienteException.class)
                .hasMessageContaining("VITE-M6")
                .hasMessageContaining("MAG01 A-01-02")
                .hasMessageContaining("disponibile 10");

        assertThat(giacenza.getQuantita()).isEqualByComparingTo("10");
    }

    @Test
    void quantitaZeroONegativaVieneRifiutata() {
        assertThatThrownBy(() -> giacenza.carica(BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> giacenza.scarica(new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}