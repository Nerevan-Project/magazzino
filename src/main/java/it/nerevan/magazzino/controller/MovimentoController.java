package it.nerevan.magazzino.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import it.nerevan.magazzino.dto.MovimentoRequest;
import it.nerevan.magazzino.dto.MovimentoResponse;
import it.nerevan.magazzino.service.MovimentoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/movimenti")
public class MovimentoController {

    private final MovimentoService movimentoService;

    public MovimentoController(MovimentoService movimentoService) {
        this.movimentoService = movimentoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovimentoResponse registra(@Valid @RequestBody MovimentoRequest request) {
        return movimentoService.registra(request);
    }
}