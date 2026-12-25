package it.nerevan.magazzino.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import it.nerevan.magazzino.model.Utente;
import it.nerevan.magazzino.repository.UtenteRepository;

/**
 * Il ponte tra la nostra tabella UTENTE e Spring Security.
 */
@Service
public class UtenteDetailsService implements UserDetailsService {

    private final UtenteRepository utenteRepository;

    public UtenteDetailsService(UtenteRepository utenteRepository) {
        this.utenteRepository = utenteRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Utente utente = utenteRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utente " + username + " non trovato"));

        return User.withUsername(utente.getUsername())
                .password(utente.getPassword())
                .roles(utente.getRuolo().name())
                .disabled(!utente.isAttivo())
                .build();
    }
}