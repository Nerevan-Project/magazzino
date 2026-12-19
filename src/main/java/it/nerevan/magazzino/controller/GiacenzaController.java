package it.nerevan.magazzino.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import it.nerevan.magazzino.dto.GiacenzeArticoloResponse;
import it.nerevan.magazzino.service.GiacenzaService;

@RestController
public class GiacenzaController {

    private final GiacenzaService giacenzaService;

    public GiacenzaController(GiacenzaService giacenzaService) {
        this.giacenzaService = giacenzaService;
    }

    @GetMapping("/api/articoli/{id}/giacenze")
    public GiacenzeArticoloResponse giacenzePerArticolo(@PathVariable Long id) {
        return giacenzaService.giacenzePerArticolo(id);
    }
}