package it.nerevan.magazzino.exception;

/** Famiglia "la richiesta è corretta ma i dati attuali non la permettono": diventa 409. */
public abstract class RegolaDiBusinessException extends ErroreApplicativoException {

    protected RegolaDiBusinessException(String titolo, String messaggio) {
        super(titolo, messaggio);
    }
}