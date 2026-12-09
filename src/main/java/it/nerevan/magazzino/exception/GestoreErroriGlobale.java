package it.nerevan.magazzino.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestoreErroriGlobale {

    @ExceptionHandler(ArticoloNonTrovatoException.class)
    public ProblemDetail gestisciArticoloNonTrovato(ArticoloNonTrovatoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problema.setTitle("Articolo non trovato");
        return problema;
    }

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

    @ExceptionHandler(CodiceArticoloDuplicatoException.class)
    public ProblemDetail gestisciCodiceDuplicato(CodiceArticoloDuplicatoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problema.setTitle("Codice articolo duplicato");
        return problema;
    }
}