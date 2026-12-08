package it.nerevan.magazzino.controller;

import it.nerevan.magazzino.dto.ArticoloRequest;
import it.nerevan.magazzino.dto.ArticoloResponse;
import it.nerevan.magazzino.service.ArticoloService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/articoli")
public class ArticoloController {

    private final ArticoloService articoloService;

    public ArticoloController(ArticoloService articoloService) {
        this.articoloService = articoloService;
    }

    @GetMapping
    public List<ArticoloResponse> lista() {
        return articoloService.trovaTutti();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArticoloResponse> dettaglio(@PathVariable Long id) {
        return articoloService.trovaPerId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ArticoloResponse> crea(@RequestBody ArticoloRequest request) {
        ArticoloResponse creato = articoloService.crea(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creato.id())
                .toUri();
        return ResponseEntity.created(location).body(creato);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ArticoloResponse> aggiorna(@PathVariable Long id,
                                                     @RequestBody ArticoloRequest request) {
        return articoloService.aggiorna(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> elimina(@PathVariable Long id) {
        if (articoloService.elimina(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}