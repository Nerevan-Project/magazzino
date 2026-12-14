package it.nerevan.magazzino;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Avvia un MariaDB usa e getta in Docker per i test.
 * Si attiva nelle classi di test con @Import(TestcontainersConfiguration.class).
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    MariaDBContainer<?> mariaDbContainer() {
        // stessa versione che usi in sviluppo, così i test sono realistici
        return new MariaDBContainer<>(DockerImageName.parse("mariadb:12.3"));
    }
}