package it.nerevan.magazzino.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;

import it.nerevan.magazzino.TestcontainersConfiguration;
import it.nerevan.magazzino.model.Ruolo;
import it.nerevan.magazzino.model.Utente;
import it.nerevan.magazzino.repository.UtenteRepository;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class UtentiInizialiTest {

    @Autowired
    private UtenteRepository utenteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UtentiIniziali utentiIniziali;

    @Test
    void allAvvioCreaAdminConPasswordCifrata() {
        Utente admin = utenteRepository.findByUsername("admin").orElseThrow();

        assertThat(admin.getRuolo()).isEqualTo(Ruolo.ADMIN);
        assertThat(admin.isAttivo()).isTrue();
        assertThat(admin.getPassword()).isNotEqualTo("admin123");
        assertThat(passwordEncoder.matches("admin123", admin.getPassword())).isTrue();
    }

    @Test
    void unSecondoAvvioNonCreaDoppioni() {
        long prima = utenteRepository.count();

        utentiIniziali.run(null);

        assertThat(utenteRepository.count()).isEqualTo(prima);
    }
}