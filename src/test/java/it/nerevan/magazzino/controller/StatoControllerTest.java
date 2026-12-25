package it.nerevan.magazzino.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.context.annotation.Import;
import it.nerevan.magazzino.config.SecurityConfig;

@WebMvcTest(StatoController.class)
@Import(SecurityConfig.class)
class StatoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getStato_restituisceOkConNomeApplicazione() throws Exception {
        mockMvc.perform(get("/api/stato"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicazione").value("magazzino"))
                .andExpect(jsonPath("$.stato").value("OK"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}