package it.nerevan.magazzino.exception;

public class ArticoloNonTrovatoException extends RisorsaNonTrovataException {

    public ArticoloNonTrovatoException(Long id) {
        super("Articolo non trovato", "Articolo con id " + id + " non trovato");
    }
}