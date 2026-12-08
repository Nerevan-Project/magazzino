package it.nerevan.magazzino.service;

import it.nerevan.magazzino.dto.ArticoloRequest;
import it.nerevan.magazzino.dto.ArticoloResponse;
import it.nerevan.magazzino.model.Articolo;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ArticoloService {

    private final Map<Long, Articolo> articoli = new ConcurrentHashMap<>();
    private final AtomicLong sequenza = new AtomicLong();

    public List<ArticoloResponse> trovaTutti() {
        return articoli.values().stream()
                .sorted(Comparator.comparing(Articolo::getId))
                .map(this::toResponse)
                .toList();
    }

    public Optional<ArticoloResponse> trovaPerId(Long id) {
        return Optional.ofNullable(articoli.get(id))
                .map(this::toResponse);
    }

    public ArticoloResponse crea(ArticoloRequest request) {
        Long id = sequenza.incrementAndGet();
        Articolo articolo = new Articolo(
                id,
                request.codice(),
                request.descrizione(),
                request.unitaMisura(),
                request.prezzo());
        articoli.put(id, articolo);
        return toResponse(articolo);
    }

    public Optional<ArticoloResponse> aggiorna(Long id, ArticoloRequest request) {
        Articolo articolo = articoli.get(id);
        if (articolo == null) {
            return Optional.empty();
        }
        articolo.setCodice(request.codice());
        articolo.setDescrizione(request.descrizione());
        articolo.setUnitaMisura(request.unitaMisura());
        articolo.setPrezzo(request.prezzo());
        return Optional.of(toResponse(articolo));
    }

    public boolean elimina(Long id) {
        return articoli.remove(id) != null;
    }

    private ArticoloResponse toResponse(Articolo articolo) {
        return new ArticoloResponse(
                articolo.getId(),
                articolo.getCodice(),
                articolo.getDescrizione(),
                articolo.getUnitaMisura(),
                articolo.getPrezzo());
    }
}