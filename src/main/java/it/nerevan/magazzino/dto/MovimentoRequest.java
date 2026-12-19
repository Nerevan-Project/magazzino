package it.nerevan.magazzino.dto;

import java.math.BigDecimal;

import it.nerevan.magazzino.model.TipoMovimento;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MovimentoRequest(

        @NotNull(message = "Il tipo di movimento è obbligatorio")
        TipoMovimento tipo,

        @NotNull(message = "L'articolo è obbligatorio")
        Long articoloId,

        // facoltative qui: quali servono dipende dal tipo, lo controlla il service
        Long ubicazioneOrigineId,
        Long ubicazioneDestinazioneId,

        @NotNull(message = "La quantità è obbligatoria")
        @Positive(message = "La quantità deve essere maggiore di zero")
        @Digits(integer = 9, fraction = 3, message = "La quantità può avere al massimo 9 cifre intere e 3 decimali")
        BigDecimal quantita,

        @Size(max = 100, message = "La causale può avere al massimo 100 caratteri")
        String causale
) {
}