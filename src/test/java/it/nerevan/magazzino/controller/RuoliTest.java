package it.nerevan.magazzino.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import it.nerevan.magazzino.config.SecurityConfig;
import it.nerevan.magazzino.dto.PaginaResponse;
import it.nerevan.magazzino.service.ArticoloService;
import it.nerevan.magazzino.service.MovimentoService;

/**
 * Chi può fare cosa: la tabella dei permessi, scritta come test.
 */
@WebMvcTest({ ArticoloController.class, MovimentoController.class, UtenteController.class })
@Import(SecurityConfig.class)
class RuoliTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ArticoloService articoloService;

    @MockitoBean
    private MovimentoService movimentoService;

    @Test
    void senzaLoginDa401ConProblemDetail() throws Exception {
        mockMvc.perform(get("/api/articoli"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Autenticazione richiesta"));
    }

    @Test
    @WithMockUser(username = "mario", roles = "MAGAZZINIERE")
    void ilMagazziniereLeggeGliArticoli() throws Exception {
        when(articoloService.cerca(any(), any(), any()))
                .thenReturn(new PaginaResponse<>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/articoli"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "mario", roles = "MAGAZZINIERE")
    void ilMagazziniereNonEliminaGliArticoli() throws Exception {
        mockMvc.perform(delete("/api/articoli/1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Operazione non consentita"));

        verifyNoInteractions(articoloService);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void lAdminEliminaGliArticoli() throws Exception {
        mockMvc.perform(delete("/api/articoli/1"))
                .andExpect(status().isNoContent());

        verify(articoloService).elimina(1L);
    }

    @Test
    @WithMockUser(username = "mario", roles = "MAGAZZINIERE")
    void ilMagazziniereRegistraIMovimenti() throws Exception {
        String carico = """
                { "tipo": "CARICO", "articoloId": 1, "ubicazioneDestinazioneId": 10, "quantita": 5 }
                """;

        mockMvc.perform(post("/api/movimenti")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(carico))
                .andExpect(status().isCreated());

        verify(movimentoService).registra(any());
    }

    @Test
    @WithMockUser(username = "mario", roles = "MAGAZZINIERE")
    void ioRestituisceUtenteERuolo() throws Exception {
        mockMvc.perform(get("/api/utenti/io"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("mario"))
                .andExpect(jsonPath("$.ruoli[0]").value("ROLE_MAGAZZINIERE"));
    }
}