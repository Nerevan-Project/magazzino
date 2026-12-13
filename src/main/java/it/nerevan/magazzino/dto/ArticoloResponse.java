package it.nerevan.magazzino.dto;

import java.math.BigDecimal;

public record ArticoloResponse(
        Long id,
        String codice,
        String descrizione,
        String unitaMisura,
        BigDecimal prezzo,
        String categoriaCodice,
        String categoriaDescrizione,
        String ubicazioneCodice
) {
}