package it.nerevan.magazzino.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import it.nerevan.magazzino.model.Ruolo;
import it.nerevan.magazzino.model.Utente;
import it.nerevan.magazzino.repository.UtenteRepository;

/**
 * All'avvio, se la tabella UTENTE è vuota, crea i primi due utenti.
 */
@Component
public class UtentiIniziali implements ApplicationRunner {

    private final UtenteRepository utenteRepository;
    private final PasswordEncoder passwordEncoder;
    private final String passwordAdmin;
    private final String passwordMagazziniere;

    public UtentiIniziali(UtenteRepository utenteRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${magazzino.utenti-iniziali.password-admin}") String passwordAdmin,
                          @Value("${magazzino.utenti-iniziali.password-magazziniere}") String passwordMagazziniere) {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
        this.passwordAdmin = passwordAdmin;
        this.passwordMagazziniere = passwordMagazziniere;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (utenteRepository.count() > 0) {
            return;
        }
        utenteRepository.save(new Utente("admin", passwordEncoder.encode(passwordAdmin), Ruolo.ADMIN));
        utenteRepository.save(new Utente("mario", passwordEncoder.encode(passwordMagazziniere), Ruolo.MAGAZZINIERE));
    }
}