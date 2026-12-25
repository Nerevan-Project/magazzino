package it.nerevan.magazzino.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import it.nerevan.magazzino.model.Utente;

public interface UtenteRepository extends JpaRepository<Utente, Long> {

    Optional<Utente> findByUsername(String username);
}