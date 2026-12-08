package it.nerevan.magazzino.controller;

import it.nerevan.magazzino.dto.StatoResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/stato")
public class StatoController {

    private final String nomeApplicazione;

    public StatoController(@Value("${spring.application.name}") String nomeApplicazione) {
        this.nomeApplicazione = nomeApplicazione;
    }

    @GetMapping
    public StatoResponse stato() {
        return new StatoResponse(nomeApplicazione, "OK", LocalDateTime.now());
    }
}