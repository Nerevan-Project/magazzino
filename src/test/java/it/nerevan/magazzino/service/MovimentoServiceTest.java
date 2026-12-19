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

import it.nerevan.magazzino.TestcontainersConfiguration;
import it.nerevan.magazzino.dto.MovimentoRequest;
import it.nerevan.magazzino.dto.MovimentoResponse;
import it.nerevan.magazzino.exception.GiacenzaInsufficienteException;
import it.nerevan.magazzino.exception.MovimentoNonValidoException;
import it.nerevan.magazzino.exception.RiferimentoNonValidoException;
import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.model.TipoMovimento;
import it.nerevan.magazzino.repository.ArticoloRepository;
import it.nerevan.magazzino.repository.CategoriaRepository;
import it.nerevan.magazzino.repository.GiacenzaRepository;
import it.nerevan.magazzino.repository.MovimentoRepository;
import it.nerevan.magazzino.repository.UbicazioneRepository;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * ATTENZIONE: qui NON mettiamo @Transactional sulla classe di test.
 * Vogliamo che il service apra e chiuda le SUE transazioni, con commit e
 * rollback veri, come in produzione. Per questo puliamo a mano in @AfterEach.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class MovimentoServiceTest {

    @Autowired
    private MovimentoService service;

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
    private Long a0101;   // MAG01 A-01-01
    private Long a0102;   // MAG01 A-01-02

    @BeforeEach
    void preparaDati() {
        articoloId = articoloRepository.save(new Articolo("TST-MOVSRV", "Articolo per movimenti", "PZ",
                new BigDecimal("1.00"), categoriaRepository.findByCodice("GEN").orElseThrow())).getId();
        a0101 = idUbicazione("A", "01", "01");
        a0102 = idUbicazione("A", "01", "02");
    }

    @AfterEach
    void pulisci() {
        // ordine inverso rispetto alle FK: prima i figli, poi il padre
        movimentoRepository.deleteAll(movimentoRepository.findByArticoloIdOrderByDataOraDesc(articoloId));
        giacenzaRepository.deleteAll(giacenzaRepository.trovaPerArticolo(articoloId));
        articoloRepository.deleteById(articoloId);
    }

    // ---------- metodi di aiuto per scrivere test corti ----------

    private Long idUbicazione(String corsia, String colonna, String piano) {
        return ubicazioneRepository
                .findByMagazzinoCodiceAndCorsiaAndColonnaAndPiano("MAG01", corsia, colonna, piano)
                .orElseThrow().getId();
    }

    private MovimentoResponse carico(Long destinazione, String qta) {
        return service.registra(new MovimentoRequest(TipoMovimento.CARICO, articoloId,
                null, destinazione, new BigDecimal(qta), "Test carico"));
    }

    private MovimentoResponse scarico(Long origine, String qta) {
        return service.registra(new MovimentoRequest(TipoMovimento.SCARICO, articoloId,
                origine, null, new BigDecimal(qta), "Test scarico"));
    }

    private MovimentoResponse trasferimento(Long origine, Long destinazione, String qta) {
        return service.registra(new MovimentoRequest(TipoMovimento.TRASFERIMENTO, articoloId,
                origine, destinazione, new BigDecimal(qta), "Test trasferimento"));
    }

    /** Rilegge la quantità dal DB (0 se la riga non esiste). */
    private BigDecimal giacenza(Long ubicazioneId) {
        return giacenzaRepository.findByArticoloIdAndUbicazioneId(articoloId, ubicazioneId)
                .map(g -> g.getQuantita())
                .orElse(BigDecimal.ZERO);
    }

    private long numeroMovimenti() {
        return movimentoRepository.findByArticoloIdOrderByDataOraDesc(articoloId).size();
    }

    // ---------- carico ----------

    @Test
    void caricoInUbicazioneVuotaCreaLaGiacenza() {
        MovimentoResponse risposta = carico(a0101, "10");

        assertThat(risposta.id()).isNotNull();
        assertThat(risposta.tipo()).isEqualTo(TipoMovimento.CARICO);
        assertThat(risposta.ubicazioneOrigine()).isNull();
        assertThat(risposta.ubicazioneDestinazione()).isEqualTo("MAG01 A-01-01");
        assertThat(giacenza(a0101)).isEqualByComparingTo("10");
    }

    @Test
    void dueCarichiSiSommanoSullaStessaGiacenza() {
        carico(a0101, "10");
        carico(a0101, "2.5");

        assertThat(giacenza(a0101)).isEqualByComparingTo("12.5");
        assertThat(giacenzaRepository.trovaPerArticolo(articoloId)).hasSize(1);
        assertThat(numeroMovimenti()).isEqualTo(2);
    }

    // ---------- scarico ----------

    @Test
    void scaricoDiminuisceLaGiacenza() {
        carico(a0101, "10");

        scarico(a0101, "4");

        assertThat(giacenza(a0101)).isEqualByComparingTo("6");
    }

    @Test
    void scaricoOltreIlDisponibileNonLasciaTracce() {
        carico(a0101, "10");

        assertThatThrownBy(() -> scarico(a0101, "11"))
                .isInstanceOf(GiacenzaInsufficienteException.class)
                .hasMessageContaining("disponibile 10")
                .hasMessageContaining("richiesta 11");

        assertThat(giacenza(a0101)).isEqualByComparingTo("10");
        assertThat(numeroMovimenti()).isEqualTo(1);   // solo il carico
    }

    @Test
    void scaricoDaUbicazioneSenzaGiacenzaVieneRifiutato() {
        assertThatThrownBy(() -> scarico(a0102, "1"))
                .isInstanceOf(GiacenzaInsufficienteException.class)
                .hasMessageContaining("MAG01 A-01-02")
                .hasMessageContaining("disponibile 0");
    }

    // ---------- trasferimento ----------

    @Test
    void trasferimentoSpostaLaMerceEIlTotaleNonCambia() {
        carico(a0101, "10");

        MovimentoResponse risposta = trasferimento(a0101, a0102, "3");

        assertThat(risposta.ubicazioneOrigine()).isEqualTo("MAG01 A-01-01");
        assertThat(risposta.ubicazioneDestinazione()).isEqualTo("MAG01 A-01-02");
        assertThat(giacenza(a0101)).isEqualByComparingTo("7");
        assertThat(giacenza(a0102)).isEqualByComparingTo("3");
        assertThat(giacenzaRepository.totalePerArticolo(articoloId)).isEqualByComparingTo("10");
    }

    @Test
    void trasferimentoConGiacenzaInsufficienteNonToccaNessunaDelleDueUbicazioni() {
        carico(a0101, "5");

        assertThatThrownBy(() -> trasferimento(a0101, a0102, "8"))
                .isInstanceOf(GiacenzaInsufficienteException.class);

        assertThat(giacenza(a0101)).isEqualByComparingTo("5");
        assertThat(giacenza(a0102)).isEqualByComparingTo("0");
        assertThat(numeroMovimenti()).isEqualTo(1);
    }

    // ---------- richieste non valide ----------

    @Test
    void seLaRigaDiMovimentoFallisceAncheLeGiacenzeTornanoIndietro() {
        carico(a0101, "10");
        // 101 caratteri: la colonna causale è VARCHAR(100). Chiamando il service
        // direttamente saltiamo @Valid del controller, quindi l'errore arriva dal DB
        // sull'INSERT del movimento, DOPO che l'UPDATE dell'origine e l'INSERT
        // della giacenza di destinazione sono già stati spediti a MariaDB.
        String causaleTroppoLunga = "x".repeat(101);
        MovimentoRequest richiesta = new MovimentoRequest(TipoMovimento.TRASFERIMENTO, articoloId,
                a0101, a0102, new BigDecimal("4"), causaleTroppoLunga);

        assertThatThrownBy(() -> service.registra(richiesta))
                .isInstanceOf(DataIntegrityViolationException.class);

        // il rollback ha annullato tutto: origine ancora a 10, destinazione mai nata
        assertThat(giacenza(a0101)).isEqualByComparingTo("10");
        assertThat(giacenzaRepository.findByArticoloIdAndUbicazioneId(articoloId, a0102)).isEmpty();
        assertThat(numeroMovimenti()).isEqualTo(1);
    }


    @Test
    void caricoSenzaDestinazioneVieneRifiutato() {
        assertThatThrownBy(() -> carico(null, "1"))
                .isInstanceOf(MovimentoNonValidoException.class)
                .hasMessageContaining("destinazione");
    }

    @Test
    void trasferimentoNellaStessaUbicazioneVieneRifiutato() {
        assertThatThrownBy(() -> trasferimento(a0101, a0101, "1"))
                .isInstanceOf(MovimentoNonValidoException.class);
    }

    @Test
    void ubicazioneInesistenteVieneRifiutata() {
        assertThatThrownBy(() -> carico(999_999L, "1"))
                .isInstanceOf(RiferimentoNonValidoException.class)
                .hasMessageContaining("Ubicazione");
    }
}