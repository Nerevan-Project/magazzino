package it.nerevan.magazzino.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import it.nerevan.magazzino.config.SecurityConfig;
import it.nerevan.magazzino.dto.PaginaResponse;
import it.nerevan.magazzino.model.Ruolo;
import it.nerevan.magazzino.model.Utente;
import it.nerevan.magazzino.repository.UtenteRepository;
import it.nerevan.magazzino.service.ArticoloService;
import it.nerevan.magazzino.service.UtenteDetailsService;

/**
 * Qui NON c'è @WithMockUser: proviamo proprio il controllo all'ingresso.
 */
@WebMvcTest(ArticoloController.class)
@Import({ SecurityConfig.class, UtenteDetailsService.class })
class SicurezzaTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ArticoloService articoloService;

    @MockitoBean
    private UtenteRepository utenteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Utente admin;

    @BeforeEach
    void preparaUtente() {
        admin = new Utente("admin", passwordEncoder.encode("admin123"), Ruolo.ADMIN);
        when(utenteRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
    }

    @Test
    void senzaCredenzialiDa401EIlServiceNonVieneChiamato() throws Exception {
        mockMvc.perform(delete("/api/articoli/1"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists("WWW-Authenticate"));

        verifyNoInteractions(articoloService);
    }

    @Test
    void passwordSbagliataDa401() throws Exception {
        mockMvc.perform(get("/api/articoli").with(httpBasic("admin", "sbagliata")))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(articoloService);
    }

    @Test
    void credenzialiGiusteDanno200() throws Exception {
        when(articoloService.cerca(any(), any(), any()))
                .thenReturn(new PaginaResponse<>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/articoli").with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk());
    }

    @Test
    void utenteInesistenteDa401() throws Exception {
        mockMvc.perform(get("/api/articoli").with(httpBasic("fantasma", "admin123")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void utenteDisattivatoDa401AncheConPasswordGiusta() throws Exception {
        admin.disattiva();

        mockMvc.perform(get("/api/articoli").with(httpBasic("admin", "admin123")))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(articoloService);
    }
}