package it.nerevan.magazzino.dto;

import java.math.BigDecimal;

public record ArticoloRequest(
        String codice,
        String descrizione,
        String unitaMisura,
        BigDecimal prezzo
) {
}