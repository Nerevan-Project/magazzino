package it.nerevan.magazzino.exception;

/** Famiglia "non esiste": diventa 404. */
public abstract class RisorsaNonTrovataException extends ErroreApplicativoException {

    protected RisorsaNonTrovataException(String titolo, String messaggio) {
        super(titolo, messaggio);
    }
}