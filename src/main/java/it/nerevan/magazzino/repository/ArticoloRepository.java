package it.nerevan.magazzino.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import it.nerevan.magazzino.model.Articolo;

public interface ArticoloRepository extends JpaRepository<Articolo, Long> {

    boolean existsByCodiceIgnoreCase(String codice);

    boolean existsByCodiceIgnoreCaseAndIdNot(String codice, Long id);

    @Query("""
            select a from Articolo a
            join fetch a.categoria c
            left join fetch a.ubicazione
            where (:testo is null
                   or a.codice like concat('%', :testo, '%')
                   or a.descrizione like concat('%', :testo, '%'))
              and (:categoria is null or c.codice = :categoria)
            """)
    Page<Articolo> cerca(@Param("testo") String testo,
                         @Param("categoria") String categoria,
                         Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"categoria", "ubicazione"})
    Optional<Articolo> findById(Long id);
}