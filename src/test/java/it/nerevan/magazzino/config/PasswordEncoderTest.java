package it.nerevan.magazzino.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** JUnit puro: niente Spring, niente database. */
class PasswordEncoderTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void laStessaPasswordDaDueImpronteDiverseMaEntrambeValide() {
        String prima = encoder.encode("mario123");
        String seconda = encoder.encode("mario123");
        System.out.println(prima);
        System.out.println(seconda);

        assertThat(prima).isNotEqualTo(seconda).hasSize(60);
        assertThat(encoder.matches("mario123", prima)).isTrue();
        assertThat(encoder.matches("mario123", seconda)).isTrue();
        assertThat(encoder.matches("mario124", prima)).isFalse();
    }
}