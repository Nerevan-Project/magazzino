package it.nerevan.magazzino.controller;

import java.net.URI;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import it.nerevan.magazzino.dto.ArticoloRequest;
import it.nerevan.magazzino.dto.ArticoloResponse;
import it.nerevan.magazzino.dto.PaginaResponse;
import it.nerevan.magazzino.service.ArticoloService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/articoli")
public class ArticoloController {

    private final ArticoloService articoloService;

    public ArticoloController(ArticoloService articoloService) {
        this.articoloService = articoloService;
    }

    @GetMapping
    public PaginaResponse<ArticoloResponse> cerca(
            @RequestParam(required = false) String testo,
            @RequestParam(required = false) String categoria,
            @PageableDefault(size = 20, sort = "codice") Pageable pageable) {
        return articoloService.cerca(testo, categoria, pageable);
    }

    @GetMapping("/{id}")
    public ArticoloResponse trovaPerId(@PathVariable Long id) {
        return articoloService.trovaPerId(id);
    }

    @PostMapping
    public ResponseEntity<ArticoloResponse> crea(@Valid @RequestBody ArticoloRequest request) {
        ArticoloResponse creato = articoloService.crea(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creato.id())
                .toUri();
        return ResponseEntity.created(location).body(creato);
    }

    @PutMapping("/{id}")
    public ArticoloResponse aggiorna(@PathVariable Long id,
                                     @Valid @RequestBody ArticoloRequest request) {
        return articoloService.aggiorna(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void elimina(@PathVariable Long id) {
        articoloService.elimina(id);
    }
}