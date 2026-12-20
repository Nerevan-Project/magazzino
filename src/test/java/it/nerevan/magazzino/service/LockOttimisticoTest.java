package it.nerevan.magazzino.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import it.nerevan.magazzino.TestcontainersConfiguration;
import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.model.Giacenza;
import it.nerevan.magazzino.model.Ubicazione;
import it.nerevan.magazzino.repository.ArticoloRepository;
import it.nerevan.magazzino.repository.CategoriaRepository;
import it.nerevan.magazzino.repository.GiacenzaRepository;
import it.nerevan.magazzino.repository.UbicazioneRepository;

/**
 * Laboratorio sul lock ottimistico.
 * Simuliamo due operatori (A e B) che scaricano dalla STESSA giacenza
 * con due transazioni sovrapposte. Niente @Transactional sulla classe:
 * le transazioni le apriamo e chiudiamo noi con TransactionTemplate.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class LockOttimisticoTest {

    @Autowired
    private GiacenzaRepository giacenzaRepository;

    @Autowired
    private ArticoloRepository articoloRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UbicazioneRepository ubicazioneRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private Long articoloId;
    private Long giacenzaId;

    @BeforeEach
    void preparaDati() {
        Articolo articolo = articoloRepository.save(new Articolo("TST-LOCK", "Articolo per lock ottimistico",
                "PZ", new BigDecimal("1.00"), categoriaRepository.findByCodice("GEN").orElseThrow()));
        articoloId = articolo.getId();

        Ubicazione a0101 = ubicazioneRepository
                .findByMagazzinoCodiceAndCorsiaAndColonnaAndPiano("MAG01", "A", "01", "01")
                .orElseThrow();

        // situazione di partenza: 10 pezzi in MAG01 A-01-01
        giacenzaId = giacenzaRepository.save(new Giacenza(articolo, a0101, new BigDecimal("10"))).getId();
    }

    @AfterEach
    void pulisci() {
        giacenzaRepository.deleteById(giacenzaId);
        articoloRepository.deleteById(articoloId);
    }

    @Test
    void conReadCommittedIlSecondoScaricoVieneFermatoDaVersion() {
        assertThatThrownBy(() -> dueScarichiSovrapposti(TransactionDefinition.ISOLATION_READ_COMMITTED))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);

        // sul DB è rimasto solo lo scarico di B
        assertThat(quantitaSulDb()).isEqualByComparingTo("4");
    }

    @Test
    void conRepeatableReadMariaDbSiAccorgeDaSolo() {
        // isolamento di default di MariaDB (REPEATABLE READ) con innodb_snapshot_isolation=ON
        assertThatThrownBy(() -> dueScarichiSovrapposti(TransactionDefinition.ISOLATION_DEFAULT))
                .isInstanceOf(CannotAcquireLockException.class)
                .hasMessageContaining("Record has changed since last read");

        assertThat(quantitaSulDb()).isEqualByComparingTo("4");
    }

    /**
     * A legge, B legge-scarica-committa, A scarica sui dati vecchi e prova a committare.
     */
    private void dueScarichiSovrapposti(int isolamento) {
        TransactionTemplate transazioneA = new TransactionTemplate(transactionManager);
        transazioneA.setIsolationLevel(isolamento);

        // B ha una transazione SUA (REQUIRES_NEW): connessione e commit separati da A
        TransactionTemplate transazioneB = new TransactionTemplate(transactionManager);
        transazioneB.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transazioneB.setIsolationLevel(isolamento);

        transazioneA.executeWithoutResult(statoA -> {

            // 1) A legge la giacenza: 10 pezzi, versione 0
            Giacenza vistaDaA = giacenzaRepository.findById(giacenzaId).orElseThrow();

            // 2) nel frattempo B legge, scarica 6 e fa COMMIT: sul DB 4 pezzi, versione 1
            transazioneB.executeWithoutResult(statoB -> {
                Giacenza vistaDaB = giacenzaRepository.findById(giacenzaId).orElseThrow();
                vistaDaB.scarica(new BigDecimal("6"));
            });

            // 3) A ha ancora in memoria 10: il controllo "basta la merce?" passa...
            vistaDaA.scarica(new BigDecimal("6"));

            // 4) ...e all'uscita dalla lambda parte il commit di A, con l'UPDATE
        });
    }

    private BigDecimal quantitaSulDb() {
        return giacenzaRepository.findById(giacenzaId).orElseThrow().getQuantita();
    }
}