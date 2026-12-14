package it.nerevan.magazzino.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import it.nerevan.magazzino.model.Giacenza;

public interface GiacenzaRepository extends JpaRepository<Giacenza, Long> {

    Optional<Giacenza> findByArticoloIdAndUbicazioneId(Long articoloId, Long ubicazioneId);

    @Query("""
            select g from Giacenza g
            join fetch g.ubicazione u
            join fetch u.magazzino m
            where g.articolo.id = :articoloId
            order by m.codice, u.corsia, u.colonna, u.piano
            """)
    List<Giacenza> trovaPerArticolo(@Param("articoloId") Long articoloId);

    @Query("""
            select coalesce(sum(g.quantita), 0)
            from Giacenza g
            where g.articolo.id = :articoloId
            """)
    BigDecimal totalePerArticolo(@Param("articoloId") Long articoloId);
}