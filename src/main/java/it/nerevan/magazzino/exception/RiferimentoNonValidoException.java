package it.nerevan.magazzino.exception;

public class RiferimentoNonValidoException extends RichiestaNonValidaException {

    public RiferimentoNonValidoException(String entita, Long id) {
        super("Riferimento non valido", entita + " con id " + id + " inesistente");
    }
}