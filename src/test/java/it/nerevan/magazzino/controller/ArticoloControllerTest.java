package it.nerevan.magazzino.controller;

import it.nerevan.magazzino.dto.ArticoloRequest;
import it.nerevan.magazzino.dto.ArticoloResponse;
import it.nerevan.magazzino.service.ArticoloService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ArticoloController.class)
class ArticoloControllerTest {

    private static final String JSON_ARTICOLO = """
            {
              "codice": "ART001",
              "descrizione": "Bancale EUR 80x120",
              "unitaMisura": "PZ",
              "prezzo": 12.50
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ArticoloService articoloService;

    @Test
    void lista_restituisceOkConGliArticoli() throws Exception {
        when(articoloService.trovaTutti()).thenReturn(List.of(articolo(1L), articolo(2L)));

        mockMvc.perform(get("/api/articoli"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void dettaglio_articoloEsistente_restituisceOk() throws Exception {
        when(articoloService.trovaPerId(1L)).thenReturn(Optional.of(articolo(1L)));

        mockMvc.perform(get("/api/articoli/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.codice").value("ART001"));
    }

    @Test
    void dettaglio_articoloInesistente_restituisceNotFound() throws Exception {
        when(articoloService.trovaPerId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/articoli/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crea_restituisceCreatedConLocation() throws Exception {
        when(articoloService.crea(any(ArticoloRequest.class))).thenReturn(articolo(1L));

        mockMvc.perform(post("/api/articoli")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_ARTICOLO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/articoli/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.descrizione").value("Bancale EUR 80x120"));
    }

    @Test
    void aggiorna_articoloInesistente_restituisceNotFound() throws Exception {
        when(articoloService.aggiorna(eq(99L), any(ArticoloRequest.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/articoli/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_ARTICOLO))
                .andExpect(status().isNotFound());
    }

    @Test
    void elimina_articoloEsistente_restituisceNoContent() throws Exception {
        when(articoloService.elimina(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/articoli/1"))
                .andExpect(status().isNoContent());

        verify(articoloService).elimina(1L);
    }

    @Test
    void elimina_articoloInesistente_restituisceNotFound() throws Exception {
        when(articoloService.elimina(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/articoli/99"))
                .andExpect(status().isNotFound());
    }

    private ArticoloResponse articolo(Long id) {
        return new ArticoloResponse(id, "ART001", "Bancale EUR 80x120", "PZ", new BigDecimal("12.50"));
    }
}