package it.nerevan.magazzino.dto;

import java.util.List;

public record UtenteCorrenteResponse(String username, List<String> ruoli) {
}