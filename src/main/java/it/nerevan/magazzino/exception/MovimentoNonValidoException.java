package it.nerevan.magazzino.exception;

public class MovimentoNonValidoException extends RichiestaNonValidaException {

    public MovimentoNonValidoException(String messaggio) {
        super("Movimento non valido", messaggio);
    }
}