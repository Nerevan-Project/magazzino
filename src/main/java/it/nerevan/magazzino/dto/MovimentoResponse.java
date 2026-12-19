package it.nerevan.magazzino.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import it.nerevan.magazzino.model.TipoMovimento;

public record MovimentoResponse(
        Long id,
        TipoMovimento tipo,
        String codiceArticolo,
        String ubicazioneOrigine,       // es. "MAG01 A-01-02", null per un carico
        String ubicazioneDestinazione,  // null per uno scarico
        BigDecimal quantita,
        LocalDateTime dataOra,
        String causale
) {
}
