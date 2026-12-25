package it.nerevan.magazzino.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import it.nerevan.magazzino.dto.MovimentoRequest;
import it.nerevan.magazzino.dto.MovimentoResponse;
import it.nerevan.magazzino.exception.GiacenzaInsufficienteException;
import it.nerevan.magazzino.exception.MovimentoNonValidoException;
import it.nerevan.magazzino.model.TipoMovimento;
import it.nerevan.magazzino.service.MovimentoService;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import it.nerevan.magazzino.model.Giacenza;

import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import it.nerevan.magazzino.config.SecurityConfig;

@WebMvcTest(MovimentoController.class)
@Import(SecurityConfig.class)
@WithMockUser(roles = "MAGAZZINIERE")
class MovimentoControllerTest {

    private static final String JSON_TRASFERIMENTO = """
            {
              "tipo": "TRASFERIMENTO",
              "articoloId": 1,
              "ubicazioneOrigineId": 10,
              "ubicazioneDestinazioneId": 11,
              "quantita": 3,
              "causale": "Riordino corsia A"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovimentoService movimentoService;

    @Test
    void registraRestituisce201ConIlMovimento() throws Exception {
        when(movimentoService.registra(any(MovimentoRequest.class))).thenReturn(
                new MovimentoResponse(5L, TipoMovimento.TRASFERIMENTO, "ART-001", "MAG01 A-01-01",
                        "MAG01 A-01-02", new BigDecimal("3"), LocalDateTime.of(2026, 12, 15, 21, 0),
                        "Riordino corsia A"));

        mockMvc.perform(post("/api/movimenti")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_TRASFERIMENTO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.tipo").value("TRASFERIMENTO"))
                .andExpect(jsonPath("$.ubicazioneOrigine").value("MAG01 A-01-01"))
                .andExpect(jsonPath("$.dataOra").value("2026-12-15T21:00:00"));
    }

    @Test
    void quantitaNegativaETipoMancanteDanno400() throws Exception {
        String json = """
                { "articoloId": 1, "ubicazioneDestinazioneId": 10, "quantita": -2 }
                """;

        mockMvc.perform(post("/api/movimenti")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errori.tipo").value("Il tipo di movimento è obbligatorio"))
                .andExpect(jsonPath("$.errori.quantita").value("La quantità deve essere maggiore di zero"));

        verify(movimentoService, never()).registra(any());
    }

    @Test
    void tipoInesistenteDa400() throws Exception {
        String json = JSON_TRASFERIMENTO.replace("TRASFERIMENTO", "REGALO");

        mockMvc.perform(post("/api/movimenti")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Richiesta non leggibile"));
    }

    @Test
    void movimentoIncoerenteDa400() throws Exception {
        when(movimentoService.registra(any(MovimentoRequest.class)))
                .thenThrow(new MovimentoNonValidoException("Un carico richiede solo l'ubicazione di destinazione"));

        mockMvc.perform(post("/api/movimenti")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_TRASFERIMENTO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Movimento non valido"));
    }

    @Test
    void giacenzaInsufficienteDa409() throws Exception {
        when(movimentoService.registra(any(MovimentoRequest.class)))
                .thenThrow(new GiacenzaInsufficienteException("ART-001", "MAG01 A-01-01",
                        new BigDecimal("2.000"), new BigDecimal("3")));

        mockMvc.perform(post("/api/movimenti")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_TRASFERIMENTO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Giacenza insufficiente"))
                .andExpect(jsonPath("$.detail").value(
                        "Giacenza insufficiente per l'articolo ART-001 in MAG01 A-01-01: disponibile 2, richiesta 3"));
    }

    @Test
    void conflittoDiConcorrenzaDa409() throws Exception {
        when(movimentoService.registra(any(MovimentoRequest.class)))
                .thenThrow(new ObjectOptimisticLockingFailureException(Giacenza.class, 7L));

        mockMvc.perform(post("/api/movimenti")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_TRASFERIMENTO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Modifica concorrente"));
    }
}