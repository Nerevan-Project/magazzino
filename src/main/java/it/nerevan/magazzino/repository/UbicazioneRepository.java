package it.nerevan.magazzino.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import it.nerevan.magazzino.model.Ubicazione;

public interface UbicazioneRepository extends JpaRepository<Ubicazione, Long> {

    Optional<Ubicazione> findByMagazzinoCodiceAndCorsiaAndColonnaAndPiano(
            String codiceMagazzino, String corsia, String colonna, String piano);
}