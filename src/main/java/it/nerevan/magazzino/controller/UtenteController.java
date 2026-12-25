package it.nerevan.magazzino.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.nerevan.magazzino.dto.UtenteCorrenteResponse;

@RestController
@RequestMapping("/api/utenti")
public class UtenteController {

    /** Chi sono? Servirà ad Angular per sapere quali pulsanti mostrare. */
    @GetMapping("/io")
    public UtenteCorrenteResponse io(Authentication utente) {
        List<String> ruoli = utente.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        return new UtenteCorrenteResponse(utente.getName(), ruoli);
    }
}