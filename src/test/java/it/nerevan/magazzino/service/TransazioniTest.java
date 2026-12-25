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
import org.springframework.transaction.UnexpectedRollbackException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import it.nerevan.magazzino.TestcontainersConfiguration;
import it.nerevan.magazzino.dto.MovimentoRequest;
import it.nerevan.magazzino.exception.GiacenzaInsufficienteException;
import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.model.TipoMovimento;
import it.nerevan.magazzino.repository.ArticoloRepository;
import it.nerevan.magazzino.repository.CategoriaRepository;
import it.nerevan.magazzino.repository.GiacenzaRepository;
import it.nerevan.magazzino.repository.MovimentoRepository;
import it.nerevan.magazzino.repository.UbicazioneRepository;

/**
 * "Laboratorio" sulle transazioni: non prova una funzionalità del magazzino,
 * ma il comportamento di @Transactional (rollback, rollbackFor, propagazione).
 */
@SpringBootTest
@Import({ TestcontainersConfiguration.class,
          TransazioniTest.OperazioniDiProva.class,
          TransazioniTest.CaricoIndipendente.class })
class TransazioniTest {

    /** Eccezione CHECKED (estende Exception, non RuntimeException). */
    static class EtichettaNonStampataException extends Exception {
        EtichettaNonStampataException(String messaggio) {
            super(messaggio);
        }
    }

    /**
     * Bean di prova con metodi @Transactional "esterni" che chiamano
     * MovimentoService.registra(...). Registrato con @Import qui sopra:
     * essendo un bean di Spring, le sue annotazioni passano dal proxy.
     */
    static class OperazioniDiProva {

        private final MovimentoService movimentoService;
        private final CaricoIndipendente caricoIndipendente;

        OperazioniDiProva(MovimentoService movimentoService, CaricoIndipendente caricoIndipendente) {
            this.movimentoService = movimentoService;
            this.caricoIndipendente = caricoIndipendente;
        }

        /** Due movimenti nella stessa transazione: il secondo fallisce. */
        @Transactional
        public void caricoPoiScaricoImpossibile(MovimentoRequest carico, MovimentoRequest scarico) {
            movimentoService.registra(carico);
            movimentoService.registra(scarico);   // GiacenzaInsufficienteException
        }

        /** Come sopra, ma l'eccezione viene "mangiata" con un catch. */
        @Transactional
        public void caricoPoiScaricoConCatch(MovimentoRequest carico, MovimentoRequest scarico) {
            movimentoService.registra(carico);
            try {
                movimentoService.registra(scarico);
            } catch (GiacenzaInsufficienteException e) {
                // "tanto non importa"... e invece sì
            }
        }

        /** Eccezione checked SENZA rollbackFor: Spring fa COMMIT. */
        @Transactional
        public void caricoEStampaEtichetta(MovimentoRequest carico) throws EtichettaNonStampataException {
            movimentoService.registra(carico);
            throw new EtichettaNonStampataException("Stampante etichette non raggiungibile");
        }

        /** Eccezione checked CON rollbackFor: Spring fa ROLLBACK. */
        @Transactional(rollbackFor = EtichettaNonStampataException.class)
        public void caricoEStampaEtichettaConRollback(MovimentoRequest carico) throws EtichettaNonStampataException {
            movimentoService.registra(carico);
            throw new EtichettaNonStampataException("Stampante etichette non raggiungibile");
        }

        /** Il carico gira in una transazione SUA (REQUIRES_NEW), poi qui fallisce tutto. */
        @Transactional
        public void caricoIndipendentePoiErrore(MovimentoRequest carico) {
            caricoIndipendente.registra(carico);
            throw new IllegalStateException("Errore dopo il carico");
        }
    }

    /** Bean separato: REQUIRES_NEW funziona solo se la chiamata passa dal proxy. */
    static class CaricoIndipendente {

        private final MovimentoService movimentoService;

        CaricoIndipendente(MovimentoService movimentoService) {
            this.movimentoService = movimentoService;
        }

        @Transactional(propagation = Propagation.REQUIRES_NEW)
        public void registra(MovimentoRequest carico) {
            movimentoService.registra(carico);
        }
    }

    @Autowired
    private OperazioniDiProva operazioni;

    @Autowired
    private MovimentoRepository movimentoRepository;

    @Autowired
    private GiacenzaRepository giacenzaRepository;

    @Autowired
    private ArticoloRepository articoloRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UbicazioneRepository ubicazioneRepository;

    private Long articoloId;
    private Long a0101;

    @BeforeEach
    void preparaDati() {
        articoloId = articoloRepository.save(new Articolo("TST-TRANS", "Articolo per transazioni", "PZ",
                new BigDecimal("1.00"), categoriaRepository.findByCodice("GEN").orElseThrow())).getId();
        a0101 = ubicazioneRepository.findByMagazzinoCodiceAndCorsiaAndColonnaAndPiano("MAG01", "A", "01", "01")
                .orElseThrow().getId();
    }

    @AfterEach
    void pulisci() {
        movimentoRepository.deleteAll(movimentoRepository.findByArticoloIdOrderByDataOraDesc(articoloId));
        giacenzaRepository.deleteAll(giacenzaRepository.trovaPerArticolo(articoloId));
        articoloRepository.deleteById(articoloId);
    }

    private MovimentoRequest carico(String qta) {
        return new MovimentoRequest(TipoMovimento.CARICO, articoloId, null, a0101, new BigDecimal(qta), "Carico");
    }

    private MovimentoRequest scarico(String qta) {
        return new MovimentoRequest(TipoMovimento.SCARICO, articoloId, a0101, null, new BigDecimal(qta), "Scarico");
    }

    private BigDecimal giacenza() {
        return giacenzaRepository.findByArticoloIdAndUbicazioneId(articoloId, a0101)
                .map(g -> g.getQuantita())
                .orElse(BigDecimal.ZERO);
    }

    private long numeroMovimenti() {
        return movimentoRepository.findByArticoloIdOrderByDataOraDesc(articoloId).size();
    }

    // ---------- 1. REQUIRED: una sola transazione per tutti ----------

    @Test
    void conRequiredIlFallimentoDelSecondoMovimentoAnnullaAncheIlPrimo() {
        assertThatThrownBy(() -> operazioni.caricoPoiScaricoImpossibile(carico("10"), scarico("50")))
                .isInstanceOf(GiacenzaInsufficienteException.class);

        // registra(carico) era andato bene, ma faceva parte della transazione esterna
        assertThat(giacenza()).isEqualByComparingTo("0");
        assertThat(numeroMovimenti()).isZero();
    }

    @Test
    void catturareLEccezioneNonSalvaLaTransazione() {
        assertThatThrownBy(() -> operazioni.caricoPoiScaricoConCatch(carico("10"), scarico("50")))
                .isInstanceOf(UnexpectedRollbackException.class);

        assertThat(giacenza()).isEqualByComparingTo("0");
        assertThat(numeroMovimenti()).isZero();
    }

    // ---------- 2. eccezioni checked e rollbackFor ----------

    @Test
    void eccezioneCheckedSenzaRollbackForFaCommit() {
        assertThatThrownBy(() -> operazioni.caricoEStampaEtichetta(carico("10")))
                .isInstanceOf(EtichettaNonStampataException.class);

        // sorpresa: l'eccezione è arrivata al chiamante, ma il carico è stato salvato
        assertThat(giacenza()).isEqualByComparingTo("10");
        assertThat(numeroMovimenti()).isEqualTo(1);
    }

    @Test
    void eccezioneCheckedConRollbackForFaRollback() {
        assertThatThrownBy(() -> operazioni.caricoEStampaEtichettaConRollback(carico("10")))
                .isInstanceOf(EtichettaNonStampataException.class);

        assertThat(giacenza()).isEqualByComparingTo("0");
        assertThat(numeroMovimenti()).isZero();
    }

    // ---------- 3. REQUIRES_NEW: una transazione a parte ----------

    @Test
    void conRequiresNewIlCaricoSopravviveAlRollbackEsterno() {
        assertThatThrownBy(() -> operazioni.caricoIndipendentePoiErrore(carico("10")))
                .isInstanceOf(IllegalStateException.class);

        // la transazione interna aveva già fatto commit per conto suo
        assertThat(giacenza()).isEqualByComparingTo("10");
        assertThat(numeroMovimenti()).isEqualTo(1);
    }
}
