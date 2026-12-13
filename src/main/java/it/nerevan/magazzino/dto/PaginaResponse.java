package it.nerevan.magazzino.dto;

import java.util.List;

import org.springframework.data.domain.Page;

public record PaginaResponse<T>(
        List<T> contenuto,
        int pagina,
        int dimensione,
        long totaleElementi,
        int totalePagine
) {

    public static <T> PaginaResponse<T> da(Page<T> page) {
        return new PaginaResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}