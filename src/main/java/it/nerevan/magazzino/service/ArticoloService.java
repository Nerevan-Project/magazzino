package it.nerevan.magazzino.service;

import java.util.List;

import org.springframework.stereotype.Service;

import it.nerevan.magazzino.dto.ArticoloRequest;
import it.nerevan.magazzino.dto.ArticoloResponse;
import it.nerevan.magazzino.exception.ArticoloNonTrovatoException;
import it.nerevan.magazzino.exception.CodiceArticoloDuplicatoException;
import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.repository.ArticoloRepository;

@Service
public class ArticoloService {

    private final ArticoloRepository articoloRepository;

    public ArticoloService(ArticoloRepository articoloRepository) {
        this.articoloRepository = articoloRepository;
    }

    public List<ArticoloResponse> trovaTutti() {
        return articoloRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public ArticoloResponse trovaPerId(Long id) {
        return toResponse(cercaArticolo(id));
    }

    public ArticoloResponse crea(ArticoloRequest request) {
        verificaCodiceLibero(request.codice(), null);

        Articolo articolo = new Articolo(request.codice(), request.descrizione(),
                request.unitaMisura(), request.prezzo());
        Articolo salvato = articoloRepository.save(articolo);
        return toResponse(salvato);
    }

    public ArticoloResponse aggiorna(Long id, ArticoloRequest request) {
        Articolo articolo = cercaArticolo(id);
        verificaCodiceLibero(request.codice(), id);

        articolo.setCodice(request.codice());
        articolo.setDescrizione(request.descrizione());
        articolo.setUnitaMisura(request.unitaMisura());
        articolo.setPrezzo(request.prezzo());
        return toResponse(articoloRepository.save(articolo));
    }

    public void elimina(Long id) {
        if (!articoloRepository.existsById(id)) {
            throw new ArticoloNonTrovatoException(id);
        }
        articoloRepository.deleteById(id);
    }

    private Articolo cercaArticolo(Long id) {
        return articoloRepository.findById(id)
                .orElseThrow(() -> new ArticoloNonTrovatoException(id));
    }

    private void verificaCodiceLibero(String codice, Long idDaEscludere) {
        boolean giaUsato = (idDaEscludere == null)
                ? articoloRepository.existsByCodiceIgnoreCase(codice)
                : articoloRepository.existsByCodiceIgnoreCaseAndIdNot(codice, idDaEscludere);
        if (giaUsato) {
            throw new CodiceArticoloDuplicatoException(codice);
        }
    }

    private ArticoloResponse toResponse(Articolo articolo) {
        return new ArticoloResponse(articolo.getId(), articolo.getCodice(),
                articolo.getDescrizione(), articolo.getUnitaMisura(), articolo.getPrezzo());
    }
}