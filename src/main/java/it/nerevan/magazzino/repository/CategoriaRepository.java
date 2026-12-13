package it.nerevan.magazzino.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import it.nerevan.magazzino.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByCodice(String codice);
}