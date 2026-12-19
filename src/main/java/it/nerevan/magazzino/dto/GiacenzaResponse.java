package it.nerevan.magazzino.dto;

import java.math.BigDecimal;

public record GiacenzaResponse(
        Long ubicazioneId,
        String magazzino,     // es. "MAG01"
        String ubicazione,    // es. "A-01-02"
        BigDecimal quantita
) {
}
