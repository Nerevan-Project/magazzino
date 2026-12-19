package it.nerevan.magazzino.dto;

import java.math.BigDecimal;
import java.util.List;

public record GiacenzeArticoloResponse(
        Long articoloId,
        String codiceArticolo,
        String descrizioneArticolo,
        BigDecimal totale,
        List<GiacenzaResponse> ubicazioni
) {
}