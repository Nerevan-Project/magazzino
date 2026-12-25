package it.nerevan.magazzino.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;

@RestControllerAdvice
public class GestoreErroriGlobale {

    // ---------- le nostre eccezioni: un handler per FAMIGLIA ----------

    @ExceptionHandler(RisorsaNonTrovataException.class)
    public ProblemDetail gestisciNonTrovato(RisorsaNonTrovataException ex) {
        return problema(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(RichiestaNonValidaException.class)
    public ProblemDetail gestisciRichiestaNonValida(RichiestaNonValidaException ex) {
        return problema(HttpStatus.BAD_REQUEST, ex);
    }

    @ExceptionHandler(RegolaDiBusinessException.class)
    public ProblemDetail gestisciRegolaDiBusiness(RegolaDiBusinessException ex) {
        return problema(HttpStatus.CONFLICT, ex);
    }

    private ProblemDetail problema(HttpStatus stato, ErroreApplicativoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(stato, ex.getMessage());
        problema.setTitle(ex.getTitolo());
        return problema;
    }

    // ---------- eccezioni di Spring e del database ----------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail gestisciDatiNonValidi(MethodArgumentNotValidException ex) {
        Map<String, String> errori = new LinkedHashMap<>();
        for (FieldError errore : ex.getBindingResult().getFieldErrors()) {
            errori.putIfAbsent(errore.getField(), errore.getDefaultMessage());
        }

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Uno o più campi non sono validi");
        problema.setTitle("Dati non validi");
        problema.setProperty("errori", errori);
        return problema;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail gestisciJsonNonLeggibile(HttpMessageNotReadableException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Il corpo della richiesta non è un JSON valido");
        problema.setTitle("Richiesta non leggibile");
        return problema;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail gestisciViolazioneVincolo(DataIntegrityViolationException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "L'operazione viola un vincolo del database (ad esempio un codice già esistente)");
        problema.setTitle("Conflitto sui dati");
        return problema;
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ProblemDetail gestisciModificaConcorrente(ConcurrencyFailureException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "I dati sono stati modificati da un'altra operazione nello stesso momento. Riprova.");
        problema.setTitle("Modifica concorrente");
        return problema;
    }

    // ---------- sicurezza (arrivano dai filtri, tramite SecurityConfig) ----------

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail gestisciNonAutenticato(AuthenticationException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED, "Credenziali mancanti o non valide");
        problema.setTitle("Autenticazione richiesta");
        return problema;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail gestisciAccessoNegato(AccessDeniedException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN, "Il tuo ruolo non permette questa operazione");
        problema.setTitle("Operazione non consentita");
        return problema;
    }
}