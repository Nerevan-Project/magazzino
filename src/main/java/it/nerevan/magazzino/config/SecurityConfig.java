package it.nerevan.magazzino.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Le regole di accesso all'API: chi può passare e come si presenta.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final HandlerExceptionResolver gestoreEccezioni;

    public SecurityConfig(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver gestoreEccezioni) {
        this.gestoreEccezioni = gestoreEccezioni;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // 401: non so chi sei
        AuthenticationEntryPoint nonAutenticato = (request, response, ex) -> {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"magazzino\"");
            gestoreEccezioni.resolveException(request, response, null, ex);
        };
        // 403: so chi sei, ma non puoi
        AccessDeniedHandler nonAutorizzato = (request, response, ex) ->
                gestoreEccezioni.resolveException(request, response, null, ex);

        http
            .authorizeHttpRequests(richieste -> richieste
                .requestMatchers("/api/stato").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/articoli/**").authenticated()
                .requestMatchers("/api/articoli/**").hasRole("ADMIN")
                .requestMatchers("/api/movimenti/**").hasAnyRole("ADMIN", "MAGAZZINIERE")
                .anyRequest().authenticated())
            .httpBasic(basic -> basic.authenticationEntryPoint(nonAutenticato))
            .exceptionHandling(errori -> errori
                .authenticationEntryPoint(nonAutenticato)
                .accessDeniedHandler(nonAutorizzato))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sessione -> sessione
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
