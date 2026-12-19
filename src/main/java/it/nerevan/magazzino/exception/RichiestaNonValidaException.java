package it.nerevan.magazzino.exception;

/** Famiglia "la richiesta è sbagliata": diventa 400. */
public abstract class RichiestaNonValidaException extends ErroreApplicativoException {

    protected RichiestaNonValidaException(String titolo, String messaggio) {
        super(titolo, messaggio);
    }
}