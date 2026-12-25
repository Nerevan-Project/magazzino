package it.nerevan.magazzino.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import it.nerevan.magazzino.dto.ArticoloRequest;
import it.nerevan.magazzino.dto.ArticoloResponse;
import it.nerevan.magazzino.dto.PaginaResponse;
import it.nerevan.magazzino.exception.ArticoloNonTrovatoException;
import it.nerevan.magazzino.exception.CodiceArticoloDuplicatoException;
import it.nerevan.magazzino.exception.RiferimentoNonValidoException;
import it.nerevan.magazzino.service.ArticoloService;

import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import it.nerevan.magazzino.config.SecurityConfig;

@WebMvcTest(ArticoloController.class)
@Import(SecurityConfig.class)
@WithMockUser(roles = "ADMIN")
class ArticoloControllerTest {

    private static final String JSON_VALIDO = """
            {
              "codice": "ART-001",
              "descrizione": "Pallet EPAL 80x120",
              "unitaMisura": "PZ",
              "prezzo": 12.50,
              "categoriaId": 3
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ArticoloService articoloService;

        private ArticoloResponse risposta(Long id) {
        return new ArticoloResponse(id, "ART-001", "Pallet EPAL 80x120", "PZ", new BigDecimal("12.50"),
                "IMBALLI", "Materiale da imballo");
    }

    // ---------- GET ----------

   @Test
    void cercaRestituisce200ConLaPagina() throws Exception {
        PaginaResponse<ArticoloResponse> pagina =
                new PaginaResponse<>(List.of(risposta(1L), risposta(2L)), 0, 20, 2, 1);
        when(articoloService.cerca(eq("vite"), eq("MINUT"), any(Pageable.class))).thenReturn(pagina);

        mockMvc.perform(get("/api/articoli")
                        .param("testo", "vite")
                        .param("categoria", "MINUT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenuto", hasSize(2)))
                .andExpect(jsonPath("$.contenuto[0].id").value(1))
                .andExpect(jsonPath("$.contenuto[1].id").value(2))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.totaleElementi").value(2))
                .andExpect(jsonPath("$.totalePagine").value(1));
    }

    @Test
    void cercaSenzaParametriUsaPaginaZeroDimensione20OrdinataPerCodice() throws Exception {
        when(articoloService.cerca(any(), any(), any(Pageable.class)))
                .thenReturn(new PaginaResponse<>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/articoli"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(articoloService).cerca(isNull(), isNull(), captor.capture());
        Pageable usato = captor.getValue();
        assertThat(usato.getPageNumber()).isZero();
        assertThat(usato.getPageSize()).isEqualTo(20);
        assertThat(usato.getSort().getOrderFor("codice")).isNotNull();
    }

    @Test
    void cercaPassaAlServiceIParametriDiPaginaEOrdinamento() throws Exception {
        when(articoloService.cerca(any(), any(), any(Pageable.class)))
                .thenReturn(new PaginaResponse<>(List.of(), 2, 5, 0, 0));

        mockMvc.perform(get("/api/articoli")
                        .param("page", "2")
                        .param("size", "5")
                        .param("sort", "prezzo,desc"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(articoloService).cerca(isNull(), isNull(), captor.capture());
        Pageable usato = captor.getValue();
        assertThat(usato.getPageNumber()).isEqualTo(2);
        assertThat(usato.getPageSize()).isEqualTo(5);
        assertThat(usato.getSort().getOrderFor("prezzo").isDescending()).isTrue();
    }

    @Test
    void trovaPerIdEsistenteRestituisce200() throws Exception {
        when(articoloService.trovaPerId(1L)).thenReturn(risposta(1L));

        mockMvc.perform(get("/api/articoli/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.codice").value("ART-001"))
                .andExpect(jsonPath("$.prezzo").value(12.5))
                .andExpect(jsonPath("$.categoriaCodice").value("IMBALLI"));
    }

    @Test
    void trovaPerIdInesistenteRestituisce404ConProblemDetail() throws Exception {
        when(articoloService.trovaPerId(99L)).thenThrow(new ArticoloNonTrovatoException(99L));

        mockMvc.perform(get("/api/articoli/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Articolo non trovato"))
                .andExpect(jsonPath("$.detail").value("Articolo con id 99 non trovato"))
                .andExpect(jsonPath("$.instance").value("/api/articoli/99"));
    }

    // ---------- POST ----------

    @Test
    void creaRestituisce201ConLocation() throws Exception {
        when(articoloService.crea(any(ArticoloRequest.class))).thenReturn(risposta(1L));

        mockMvc.perform(post("/api/articoli")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/articoli/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.codice").value("ART-001"));
    }

    @Test
    void creaConDatiNonValidiRestituisce400ConElencoErrori() throws Exception {
        String json = """
                {
                "codice": "",
                "descrizione": "   ",
                "unitaMisura": "PZ",
                "prezzo": -5
                }
                """;

        mockMvc.perform(post("/api/articoli")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dati non validi"))
                .andExpect(jsonPath("$.errori.codice").value("Il codice è obbligatorio"))
                .andExpect(jsonPath("$.errori.descrizione").value("La descrizione è obbligatoria"))
                .andExpect(jsonPath("$.errori.prezzo").value("Il prezzo deve essere maggiore di zero"))
                .andExpect(jsonPath("$.errori.categoriaId").value("La categoria è obbligatoria"))
                .andExpect(jsonPath("$.errori.unitaMisura").doesNotExist());

        verify(articoloService, never()).crea(any());
    }

    @Test
    void creaConJsonMalformatoRestituisce400() throws Exception {
        String jsonRotto = """
                {
                "codice": "ART-001",
                "prezzo": "abc"
                }
                """;

        mockMvc.perform(post("/api/articoli")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRotto))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Richiesta non leggibile"));

        verify(articoloService, never()).crea(any());
    }

    @Test
    void creaConCodiceDuplicatoRestituisce409() throws Exception {
        when(articoloService.crea(any(ArticoloRequest.class)))
                .thenThrow(new CodiceArticoloDuplicatoException("ART-001"));

        mockMvc.perform(post("/api/articoli")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Codice articolo duplicato"))
                .andExpect(jsonPath("$.detail").value("Esiste già un articolo con codice ART-001"));
    }

    // ---------- PUT ----------

    @Test
    void aggiornaEsistenteRestituisce200() throws Exception {
        when(articoloService.aggiorna(eq(1L), any(ArticoloRequest.class))).thenReturn(risposta(1L));

        mockMvc.perform(put("/api/articoli/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void aggiornaInesistenteRestituisce404() throws Exception {
        when(articoloService.aggiorna(eq(99L), any(ArticoloRequest.class)))
                .thenThrow(new ArticoloNonTrovatoException(99L));

        mockMvc.perform(put("/api/articoli/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Articolo non trovato"));
    }

    // ---------- DELETE ----------

    @Test
    void eliminaEsistenteRestituisce204() throws Exception {
        mockMvc.perform(delete("/api/articoli/1"))
                .andExpect(status().isNoContent());

        verify(articoloService).elimina(1L);
    }

    @Test
    void eliminaInesistenteRestituisce404() throws Exception {
        doThrow(new ArticoloNonTrovatoException(99L)).when(articoloService).elimina(99L);

        mockMvc.perform(delete("/api/articoli/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Articolo non trovato"));
    }

    @Test
    void creaConViolazioneVincoloDatabaseRestituisce409() throws Exception {
        when(articoloService.crea(any()))
                .thenThrow(new DataIntegrityViolationException("Duplicate entry"));

        mockMvc.perform(post("/api/articoli")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflitto sui dati"));
    }

    @Test
    void creaConCategoriaInesistenteRestituisce400() throws Exception {
        when(articoloService.crea(any(ArticoloRequest.class)))
                .thenThrow(new RiferimentoNonValidoException("Categoria", 3L));

        mockMvc.perform(post("/api/articoli")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Riferimento non valido"))
                .andExpect(jsonPath("$.detail").value("Categoria con id 3 inesistente"));
    }
}