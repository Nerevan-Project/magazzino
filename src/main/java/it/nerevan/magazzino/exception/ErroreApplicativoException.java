package it.nerevan.magazzino.exception;

/**
 * Radice di tutti gli errori "previsti" dell'applicazione.
 * Porta con sé un titolo breve, che finisce nel campo "title" del ProblemDetail.
 */
public abstract class ErroreApplicativoException extends RuntimeException {

    private final String titolo;

    protected ErroreApplicativoException(String titolo, String messaggio) {
        super(messaggio);
        this.titolo = titolo;
    }

    public String getTitolo() {
        return titolo;
    }
}