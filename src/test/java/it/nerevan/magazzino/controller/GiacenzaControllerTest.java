package it.nerevan.magazzino.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import it.nerevan.magazzino.dto.GiacenzaResponse;
import it.nerevan.magazzino.dto.GiacenzeArticoloResponse;
import it.nerevan.magazzino.exception.ArticoloNonTrovatoException;
import it.nerevan.magazzino.service.GiacenzaService;

import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import it.nerevan.magazzino.config.SecurityConfig;

@WebMvcTest(GiacenzaController.class)
@Import(SecurityConfig.class)
@WithMockUser
class GiacenzaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GiacenzaService giacenzaService;

    @Test
    void restituisceTotaleEUbicazioni() throws Exception {
        when(giacenzaService.giacenzePerArticolo(1L)).thenReturn(new GiacenzeArticoloResponse(
                1L, "ART-001", "Pallet EPAL", new BigDecimal("10"),
                List.of(new GiacenzaResponse(10L, "MAG01", "A-01-01", new BigDecimal("7")),
                        new GiacenzaResponse(11L, "MAG01", "A-01-02", new BigDecimal("3")))));

        mockMvc.perform(get("/api/articoli/1/giacenze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codiceArticolo").value("ART-001"))
                .andExpect(jsonPath("$.totale").value(10))
                .andExpect(jsonPath("$.ubicazioni", hasSize(2)))
                .andExpect(jsonPath("$.ubicazioni[0].ubicazione").value("A-01-01"));
    }

    @Test
    void articoloInesistenteDa404() throws Exception {
        when(giacenzaService.giacenzePerArticolo(99L)).thenThrow(new ArticoloNonTrovatoException(99L));

        mockMvc.perform(get("/api/articoli/99/giacenze"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Articolo non trovato"));
    }
}
