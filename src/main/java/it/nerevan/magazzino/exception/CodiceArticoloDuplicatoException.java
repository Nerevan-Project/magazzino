package it.nerevan.magazzino.exception;

public class CodiceArticoloDuplicatoException extends RuntimeException {

    public CodiceArticoloDuplicatoException(String codice) {
        super("Esiste già un articolo con codice " + codice);
    }
}