package it.nerevan.magazzino.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nerevan.magazzino.dto.GiacenzaResponse;
import it.nerevan.magazzino.dto.GiacenzeArticoloResponse;
import it.nerevan.magazzino.exception.ArticoloNonTrovatoException;
import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.repository.ArticoloRepository;
import it.nerevan.magazzino.repository.GiacenzaRepository;

@Service
@Transactional(readOnly = true)
public class GiacenzaService {

    private final GiacenzaRepository giacenzaRepository;
    private final ArticoloRepository articoloRepository;

    public GiacenzaService(GiacenzaRepository giacenzaRepository, ArticoloRepository articoloRepository) {
        this.giacenzaRepository = giacenzaRepository;
        this.articoloRepository = articoloRepository;
    }

    /**
     * Dove si trova un articolo e quanto ce n'è in ogni ubicazione.
     * Le righe a zero (ubicazioni svuotate) non vengono mostrate.
     */
    public GiacenzeArticoloResponse giacenzePerArticolo(Long articoloId) {
        Articolo articolo = articoloRepository.findById(articoloId)
                .orElseThrow(() -> new ArticoloNonTrovatoException(articoloId));

        List<GiacenzaResponse> righe = giacenzaRepository.trovaPerArticolo(articoloId).stream()
                .filter(g -> g.getQuantita().signum() > 0)
                .map(g -> new GiacenzaResponse(
                        g.getUbicazione().getId(),
                        g.getUbicazione().getMagazzino().getCodice(),
                        g.getUbicazione().getCodice(),
                        g.getQuantita()))
                .toList();

        BigDecimal totale = righe.stream()
                .map(GiacenzaResponse::quantita)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new GiacenzeArticoloResponse(articolo.getId(), articolo.getCodice(),
                articolo.getDescrizione(), totale, righe);
    }
}
