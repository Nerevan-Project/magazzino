package it.nerevan.magazzino.exception;

import java.math.BigDecimal;

public class GiacenzaInsufficienteException extends RegolaDiBusinessException {

    public GiacenzaInsufficienteException(String codiceArticolo, String ubicazione,
                                          BigDecimal disponibile, BigDecimal richiesta) {
        super("Giacenza insufficiente",
                "Giacenza insufficiente per l'articolo " + codiceArticolo + " in " + ubicazione
                + ": disponibile " + disponibile.stripTrailingZeros().toPlainString()
                + ", richiesta " + richiesta.stripTrailingZeros().toPlainString());
    }
}