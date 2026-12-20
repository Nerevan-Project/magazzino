package it.nerevan.magazzino.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;

/**
 * Accende Spring Retry: senza questa annotazione @Retryable viene ignorata.
 */
@Configuration
@EnableRetry
public class RetryConfig {
}