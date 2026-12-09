package it.nerevan.magazzino.exception;

public class ArticoloNonTrovatoException extends RuntimeException {

    public ArticoloNonTrovatoException(Long id) {
        super("Articolo con id " + id + " non trovato");
    }
}