package it.nerevan.magazzino.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import it.nerevan.magazzino.dto.ArticoloRequest;
import it.nerevan.magazzino.dto.ArticoloResponse;
import it.nerevan.magazzino.exception.ArticoloNonTrovatoException;
import it.nerevan.magazzino.exception.CodiceArticoloDuplicatoException;
import it.nerevan.magazzino.model.Articolo;

@Service
public class ArticoloService {

    private final Map<Long, Articolo> articoli = new ConcurrentHashMap<>();
    private final AtomicLong sequenza = new AtomicLong();

    public List<ArticoloResponse> trovaTutti() {
        return articoli.values().stream()
                .map(this::toResponse)
                .toList();
    }

    public ArticoloResponse trovaPerId(Long id) {
        return toResponse(cercaArticolo(id));
    }

    public ArticoloResponse crea(ArticoloRequest request) {
        verificaCodiceLibero(request.codice(), null);

        Long id = sequenza.incrementAndGet();
        Articolo articolo = new Articolo(id, request.codice(), request.descrizione(),
                request.unitaMisura(), request.prezzo());
        articoli.put(id, articolo);
        return toResponse(articolo);
    }

    public ArticoloResponse aggiorna(Long id, ArticoloRequest request) {
        Articolo articolo = cercaArticolo(id);
        verificaCodiceLibero(request.codice(), id);

        articolo.setCodice(request.codice());
        articolo.setDescrizione(request.descrizione());
        articolo.setUnitaMisura(request.unitaMisura());
        articolo.setPrezzo(request.prezzo());
        return toResponse(articolo);
    }

    public void elimina(Long id) {
        if (articoli.remove(id) == null) {
            throw new ArticoloNonTrovatoException(id);
        }
    }

    private Articolo cercaArticolo(Long id) {
        return Optional.ofNullable(articoli.get(id))
                .orElseThrow(() -> new ArticoloNonTrovatoException(id));
    }

    private void verificaCodiceLibero(String codice, Long idDaEscludere) {
        boolean giaUsato = articoli.values().stream()
                .anyMatch(a -> a.getCodice().equalsIgnoreCase(codice)
                        && !a.getId().equals(idDaEscludere));
        if (giaUsato) {
            throw new CodiceArticoloDuplicatoException(codice);
        }
    }

    private ArticoloResponse toResponse(Articolo articolo) {
        return new ArticoloResponse(articolo.getId(), articolo.getCodice(),
                articolo.getDescrizione(), articolo.getUnitaMisura(), articolo.getPrezzo());
    }
}