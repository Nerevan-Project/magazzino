package it.nerevan.magazzino.dto;

import java.time.LocalDateTime;

public record StatoResponse(
        String applicazione,
        String stato,
        LocalDateTime timestamp
) {
}