package it.nerevan.magazzino.exception;

public class CodiceArticoloDuplicatoException extends RegolaDiBusinessException {

    public CodiceArticoloDuplicatoException(String codice) {
        super("Codice articolo duplicato", "Esiste già un articolo con codice " + codice);
    }
}