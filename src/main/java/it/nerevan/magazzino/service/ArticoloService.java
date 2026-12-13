package it.nerevan.magazzino.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nerevan.magazzino.dto.ArticoloRequest;
import it.nerevan.magazzino.dto.ArticoloResponse;
import it.nerevan.magazzino.dto.PaginaResponse;
import it.nerevan.magazzino.exception.ArticoloNonTrovatoException;
import it.nerevan.magazzino.exception.CodiceArticoloDuplicatoException;
import it.nerevan.magazzino.exception.RiferimentoNonValidoException;
import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.model.Categoria;
import it.nerevan.magazzino.model.Ubicazione;
import it.nerevan.magazzino.repository.ArticoloRepository;
import it.nerevan.magazzino.repository.CategoriaRepository;
import it.nerevan.magazzino.repository.UbicazioneRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import it.nerevan.magazzino.dto.PaginaResponse;

@Service
@Transactional(readOnly = true)
public class ArticoloService {

    private final ArticoloRepository articoloRepository;
    private final CategoriaRepository categoriaRepository;
    private final UbicazioneRepository ubicazioneRepository;

    public ArticoloService(ArticoloRepository articoloRepository,
                           CategoriaRepository categoriaRepository,
                           UbicazioneRepository ubicazioneRepository) {
        this.articoloRepository = articoloRepository;
        this.categoriaRepository = categoriaRepository;
        this.ubicazioneRepository = ubicazioneRepository;
    }

    public PaginaResponse<ArticoloResponse> cerca(String testo, String categoria, Pageable pageable) {
        Page<ArticoloResponse> pagina = articoloRepository.cerca(testo, categoria, pageable)
                .map(this::toResponse);
        return PaginaResponse.da(pagina);
    }

    public ArticoloResponse trovaPerId(Long id) {
        return toResponse(cercaArticolo(id));
    }

    @Transactional
    public ArticoloResponse crea(ArticoloRequest request) {
        verificaCodiceLibero(request.codice(), null);

        Articolo articolo = new Articolo(request.codice(), request.descrizione(),
                request.unitaMisura(), request.prezzo(), cercaCategoria(request.categoriaId()));
        articolo.setUbicazione(cercaUbicazione(request.ubicazioneId()));

        Articolo salvato = articoloRepository.save(articolo);
        return toResponse(salvato);
    }

    @Transactional
    public ArticoloResponse aggiorna(Long id, ArticoloRequest request) {
        Articolo articolo = cercaArticolo(id);
        verificaCodiceLibero(request.codice(), id);

        articolo.setCodice(request.codice());
        articolo.setDescrizione(request.descrizione());
        articolo.setUnitaMisura(request.unitaMisura());
        articolo.setPrezzo(request.prezzo());
        articolo.setCategoria(cercaCategoria(request.categoriaId()));
        articolo.setUbicazione(cercaUbicazione(request.ubicazioneId()));
        return toResponse(articoloRepository.save(articolo));
    }

    @Transactional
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

    private Categoria cercaCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RiferimentoNonValidoException("Categoria", categoriaId));
    }

    private Ubicazione cercaUbicazione(Long ubicazioneId) {
        if (ubicazioneId == null) {
            return null;
        }
        return ubicazioneRepository.findById(ubicazioneId)
                .orElseThrow(() -> new RiferimentoNonValidoException("Ubicazione", ubicazioneId));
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
        Ubicazione ubicazione = articolo.getUbicazione();
        return new ArticoloResponse(
                articolo.getId(),
                articolo.getCodice(),
                articolo.getDescrizione(),
                articolo.getUnitaMisura(),
                articolo.getPrezzo(),
                articolo.getCategoria().getCodice(),
                articolo.getCategoria().getDescrizione(),
                ubicazione != null ? ubicazione.getCodice() : null);
    }
}