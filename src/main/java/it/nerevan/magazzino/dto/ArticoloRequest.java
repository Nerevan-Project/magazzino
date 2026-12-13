package it.nerevan.magazzino.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ArticoloRequest(

        @NotBlank(message = "Il codice è obbligatorio")
        @Size(max = 20, message = "Il codice può avere al massimo 20 caratteri")
        String codice,

        @NotBlank(message = "La descrizione è obbligatoria")
        @Size(max = 100, message = "La descrizione può avere al massimo 100 caratteri")
        String descrizione,

        @NotBlank(message = "L'unità di misura è obbligatoria")
        @Size(max = 10, message = "L'unità di misura può avere al massimo 10 caratteri")
        String unitaMisura,

        @NotNull(message = "Il prezzo è obbligatorio")
        @Positive(message = "Il prezzo deve essere maggiore di zero")
        @Digits(integer = 8, fraction = 2, message = "Il prezzo può avere al massimo 8 cifre intere e 2 decimali")
        BigDecimal prezzo,

        @NotNull(message = "La categoria è obbligatoria")
        Long categoriaId,

        Long ubicazioneId
) {
}