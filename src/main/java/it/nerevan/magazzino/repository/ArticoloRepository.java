package it.nerevan.magazzino.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import it.nerevan.magazzino.model.Articolo;

public interface ArticoloRepository extends JpaRepository<Articolo, Long> {

    boolean existsByCodiceIgnoreCase(String codice);

    boolean existsByCodiceIgnoreCaseAndIdNot(String codice, Long id);
}