package it.nerevan.magazzino.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import it.nerevan.magazzino.model.Movimento;

public interface MovimentoRepository extends JpaRepository<Movimento, Long> {

    List<Movimento> findByArticoloIdOrderByDataOraDesc(Long articoloId);
}