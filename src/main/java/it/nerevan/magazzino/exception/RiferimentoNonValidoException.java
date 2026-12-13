package it.nerevan.magazzino.exception;

public class RiferimentoNonValidoException extends RuntimeException {

    public RiferimentoNonValidoException(String entita, Long id) {
        super(entita + " con id " + id + " inesistente");
    }
}