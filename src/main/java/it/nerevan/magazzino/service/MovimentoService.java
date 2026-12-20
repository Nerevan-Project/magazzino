package it.nerevan.magazzino.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nerevan.magazzino.dto.MovimentoRequest;
import it.nerevan.magazzino.dto.MovimentoResponse;
import it.nerevan.magazzino.exception.GiacenzaInsufficienteException;
import it.nerevan.magazzino.exception.MovimentoNonValidoException;
import it.nerevan.magazzino.exception.RiferimentoNonValidoException;
import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.model.Giacenza;
import it.nerevan.magazzino.model.Movimento;
import it.nerevan.magazzino.model.Ubicazione;
import it.nerevan.magazzino.repository.ArticoloRepository;
import it.nerevan.magazzino.repository.GiacenzaRepository;
import it.nerevan.magazzino.repository.MovimentoRepository;
import it.nerevan.magazzino.repository.UbicazioneRepository;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;

@Service
@Transactional(readOnly = true)
public class MovimentoService {

    private final MovimentoRepository movimentoRepository;
    private final GiacenzaRepository giacenzaRepository;
    private final ArticoloRepository articoloRepository;
    private final UbicazioneRepository ubicazioneRepository;

    public MovimentoService(MovimentoRepository movimentoRepository,
                            GiacenzaRepository giacenzaRepository,
                            ArticoloRepository articoloRepository,
                            UbicazioneRepository ubicazioneRepository) {
        this.movimentoRepository = movimentoRepository;
        this.giacenzaRepository = giacenzaRepository;
        this.articoloRepository = articoloRepository;
        this.ubicazioneRepository = ubicazioneRepository;
    }

    /**
     * Registra un movimento e aggiorna le giacenze, tutto in UNA transazione:
     * o va a buon fine tutto (giacenze + riga di movimento), o non resta niente.
     *
     * Se un altro operatore ha modificato la stessa giacenza nel frattempo
     * (conflitto di concorrenza), il tentativo va in rollback e viene ripetuto
     * da capo, in una transazione nuova: al massimo 3 tentativi in tutto.
     */
    @Retryable(
            retryFor = { ConcurrencyFailureException.class, DataIntegrityViolationException.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 50, multiplier = 2))
    @Transactional
    public MovimentoResponse registra(MovimentoRequest request) {
        verificaUbicazioniPerTipo(request);

        Articolo articolo = articoloRepository.findById(request.articoloId())
                .orElseThrow(() -> new RiferimentoNonValidoException("Articolo", request.articoloId()));
        BigDecimal quantita = request.quantita();

        Movimento movimento = switch (request.tipo()) {
            case CARICO -> {
                Ubicazione destinazione = cercaUbicazione(request.ubicazioneDestinazioneId());
                carica(articolo, destinazione, quantita);
                yield Movimento.carico(articolo, destinazione, quantita, request.causale());
            }
            case SCARICO -> {
                Ubicazione origine = cercaUbicazione(request.ubicazioneOrigineId());
                scarica(articolo, origine, quantita);
                yield Movimento.scarico(articolo, origine, quantita, request.causale());
            }
            case TRASFERIMENTO -> {
                Ubicazione origine = cercaUbicazione(request.ubicazioneOrigineId());
                Ubicazione destinazione = cercaUbicazione(request.ubicazioneDestinazioneId());
                scarica(articolo, origine, quantita);       // prima tolgo...
                carica(articolo, destinazione, quantita);   // ...poi metto
                yield Movimento.trasferimento(articolo, origine, destinazione, quantita, request.causale());
            }
        };

        return toResponse(movimentoRepository.save(movimento));
    }

    private void carica(Articolo articolo, Ubicazione ubicazione, BigDecimal quantita) {
        // se l'articolo non è mai stato in quell'ubicazione, nasce una giacenza a zero
        Giacenza giacenza = giacenzaRepository
                .findByArticoloIdAndUbicazioneId(articolo.getId(), ubicazione.getId())
                .orElseGet(() -> giacenzaRepository.save(new Giacenza(articolo, ubicazione, BigDecimal.ZERO)));
        giacenza.carica(quantita);
        // niente save(): la giacenza è "managed", Hibernate fa l'UPDATE al commit
    }

    private void scarica(Articolo articolo, Ubicazione ubicazione, BigDecimal quantita) {
        Giacenza giacenza = giacenzaRepository
                .findByArticoloIdAndUbicazioneId(articolo.getId(), ubicazione.getId())
                .orElseThrow(() -> new GiacenzaInsufficienteException(articolo.getCodice(),
                        etichetta(ubicazione), BigDecimal.ZERO, quantita));
        giacenza.scarica(quantita);
    }

    private void verificaUbicazioniPerTipo(MovimentoRequest request) {
        Long origine = request.ubicazioneOrigineId();
        Long destinazione = request.ubicazioneDestinazioneId();

        switch (request.tipo()) {
            case CARICO -> {
                if (destinazione == null || origine != null) {
                    throw new MovimentoNonValidoException(
                            "Un carico richiede solo l'ubicazione di destinazione");
                }
            }
            case SCARICO -> {
                if (origine == null || destinazione != null) {
                    throw new MovimentoNonValidoException(
                            "Uno scarico richiede solo l'ubicazione di origine");
                }
            }
            case TRASFERIMENTO -> {
                if (origine == null || destinazione == null) {
                    throw new MovimentoNonValidoException(
                            "Un trasferimento richiede ubicazione di origine e di destinazione");
                }
                if (origine.equals(destinazione)) {
                    throw new MovimentoNonValidoException(
                            "Origine e destinazione del trasferimento devono essere diverse");
                }
            }
        }
    }

    private Ubicazione cercaUbicazione(Long id) {
        return ubicazioneRepository.findById(id)
                .orElseThrow(() -> new RiferimentoNonValidoException("Ubicazione", id));
    }

    private static String etichetta(Ubicazione ubicazione) {
        return ubicazione == null ? null
                : ubicazione.getMagazzino().getCodice() + " " + ubicazione.getCodice();
    }

    private MovimentoResponse toResponse(Movimento movimento) {
        return new MovimentoResponse(
                movimento.getId(),
                movimento.getTipo(),
                movimento.getArticolo().getCodice(),
                etichetta(movimento.getUbicazioneOrigine()),
                etichetta(movimento.getUbicazioneDestinazione()),
                movimento.getQuantita(),
                movimento.getDataOra(),
                movimento.getCausale());
    }
}
