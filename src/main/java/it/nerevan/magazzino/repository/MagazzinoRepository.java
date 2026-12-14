package it.nerevan.magazzino.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import it.nerevan.magazzino.model.Magazzino;

public interface MagazzinoRepository extends JpaRepository<Magazzino, Long> {

    Optional<Magazzino> findByCodice(String codice);
}