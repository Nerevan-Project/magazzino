package it.nerevan.magazzino.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.nerevan.magazzino.dto.ArticoloRequest;
import it.nerevan.magazzino.dto.ArticoloResponse;
import it.nerevan.magazzino.exception.ArticoloNonTrovatoException;
import it.nerevan.magazzino.exception.CodiceArticoloDuplicatoException;

class ArticoloServiceTest {

    private ArticoloService service;

    @BeforeEach
    void setUp() {
        service = new ArticoloService();
    }

    private ArticoloRequest richiesta(String codice) {
        return new ArticoloRequest(codice, "Pallet EPAL 80x120", "PZ", new BigDecimal("12.50"));
    }

    @Test
    void creaAssegnaIdERestituisceIDati() {
        ArticoloResponse creato = service.crea(richiesta("ART-001"));

        assertThat(creato.id()).isEqualTo(1L);
        assertThat(creato.codice()).isEqualTo("ART-001");
        assertThat(creato.descrizione()).isEqualTo("Pallet EPAL 80x120");
        assertThat(creato.unitaMisura()).isEqualTo("PZ");
        assertThat(creato.prezzo()).isEqualByComparingTo("12.50");
    }

    @Test
    void trovaTuttiRestituisceTuttiGliArticoli() {
        service.crea(richiesta("ART-001"));
        service.crea(richiesta("ART-002"));

        assertThat(service.trovaTutti()).hasSize(2);
    }

    @Test
    void trovaPerIdEsistenteRestituisceLArticolo() {
        ArticoloResponse creato = service.crea(richiesta("ART-001"));

        ArticoloResponse trovato = service.trovaPerId(creato.id());

        assertThat(trovato.codice()).isEqualTo("ART-001");
    }

    @Test
    void trovaPerIdInesistenteLanciaEccezione() {
        assertThatThrownBy(() -> service.trovaPerId(99L))
                .isInstanceOf(ArticoloNonTrovatoException.class)
                .hasMessage("Articolo con id 99 non trovato");
    }

    @Test
    void aggiornaModificaIDati() {
        ArticoloResponse creato = service.crea(richiesta("ART-001"));
        ArticoloRequest modifica = new ArticoloRequest("ART-001", "Pallet EPAL usato", "PZ",
                new BigDecimal("8.00"));

        ArticoloResponse aggiornato = service.aggiorna(creato.id(), modifica);

        assertThat(aggiornato.id()).isEqualTo(creato.id());
        assertThat(aggiornato.descrizione()).isEqualTo("Pallet EPAL usato");
        assertThat(aggiornato.prezzo()).isEqualByComparingTo("8.00");
    }

    @Test
    void aggiornaInesistenteLanciaEccezione() {
        assertThatThrownBy(() -> service.aggiorna(99L, richiesta("ART-001")))
                .isInstanceOf(ArticoloNonTrovatoException.class);
    }

    @Test
    void eliminaRimuoveLArticolo() {
        ArticoloResponse creato = service.crea(richiesta("ART-001"));

        service.elimina(creato.id());

        assertThat(service.trovaTutti()).isEmpty();
        assertThatThrownBy(() -> service.trovaPerId(creato.id()))
                .isInstanceOf(ArticoloNonTrovatoException.class);
    }

    @Test
    void eliminaInesistenteLanciaEccezione() {
        assertThatThrownBy(() -> service.elimina(99L))
                .isInstanceOf(ArticoloNonTrovatoException.class);
    }

    @Test
    void creaConCodiceGiaUsatoLanciaEccezione() {
        service.crea(richiesta("ART-001"));

        assertThatThrownBy(() -> service.crea(richiesta("ART-001")))
                .isInstanceOf(CodiceArticoloDuplicatoException.class)
                .hasMessage("Esiste già un articolo con codice ART-001");
    }

    @Test
    void creaConCodiceUgualeMaInMinuscoloLanciaEccezione() {
        service.crea(richiesta("ART-001"));

        assertThatThrownBy(() -> service.crea(richiesta("art-001")))
                .isInstanceOf(CodiceArticoloDuplicatoException.class);
    }

    @Test
    void aggiornaConCodiceDiUnAltroArticoloLanciaEccezione() {
        service.crea(richiesta("ART-001"));
        ArticoloResponse secondo = service.crea(richiesta("ART-002"));

        assertThatThrownBy(() -> service.aggiorna(secondo.id(), richiesta("ART-001")))
                .isInstanceOf(CodiceArticoloDuplicatoException.class);
    }
}