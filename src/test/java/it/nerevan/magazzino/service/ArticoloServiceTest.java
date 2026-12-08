package it.nerevan.magazzino.service;

import it.nerevan.magazzino.dto.ArticoloRequest;
import it.nerevan.magazzino.dto.ArticoloResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ArticoloServiceTest {

    private ArticoloService service;

    @BeforeEach
    void setUp() {
        service = new ArticoloService();
    }

    @Test
    void crea_assegnaIdProgressivi() {
        ArticoloResponse primo = service.crea(richiesta("ART001"));
        ArticoloResponse secondo = service.crea(richiesta("ART002"));

        assertThat(primo.id()).isEqualTo(1L);
        assertThat(secondo.id()).isEqualTo(2L);
        assertThat(service.trovaTutti()).hasSize(2);
    }

    @Test
    void trovaPerId_idInesistente_restituisceVuoto() {
        assertThat(service.trovaPerId(99L)).isEmpty();
    }

    @Test
    void aggiorna_modificaIDatiDellArticolo() {
        ArticoloResponse creato = service.crea(richiesta("ART001"));

        Optional<ArticoloResponse> aggiornato = service.aggiorna(creato.id(),
                new ArticoloRequest("ART001", "Bancale EUR", "PZ", new BigDecimal("12.50")));

        assertThat(aggiornato).isPresent();
        assertThat(aggiornato.get().descrizione()).isEqualTo("Bancale EUR");
        assertThat(aggiornato.get().prezzo()).isEqualByComparingTo("12.50");
    }

    @Test
    void elimina_restituisceTrueSoloSeLArticoloEsisteva() {
        ArticoloResponse creato = service.crea(richiesta("ART001"));

        assertThat(service.elimina(creato.id())).isTrue();
        assertThat(service.elimina(creato.id())).isFalse();
        assertThat(service.trovaPerId(creato.id())).isEmpty();
    }

    private ArticoloRequest richiesta(String codice) {
        return new ArticoloRequest(codice, "Descrizione " + codice, "PZ", new BigDecimal("10.00"));
    }
}