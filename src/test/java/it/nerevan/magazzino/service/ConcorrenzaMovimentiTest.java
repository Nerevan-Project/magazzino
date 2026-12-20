package it.nerevan.magazzino.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import it.nerevan.magazzino.TestcontainersConfiguration;
import it.nerevan.magazzino.dto.MovimentoRequest;
import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.model.TipoMovimento;
import it.nerevan.magazzino.repository.ArticoloRepository;
import it.nerevan.magazzino.repository.CategoriaRepository;
import it.nerevan.magazzino.repository.GiacenzaRepository;
import it.nerevan.magazzino.repository.MovimentoRepository;
import it.nerevan.magazzino.repository.UbicazioneRepository;

/**
 * Due operatori che registrano movimenti NELLO STESSO ISTANTE, con thread veri.
 * Come in MovimentoServiceTest: niente @Transactional sulla classe, pulizia a mano.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ConcorrenzaMovimentiTest {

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

    @BeforeEach
    void preparaDati() {
        articoloId = articoloRepository.save(new Articolo("TST-CONC", "Articolo per concorrenza", "PZ",
                new BigDecimal("1.00"), categoriaRepository.findByCodice("GEN").orElseThrow())).getId();
        a0101 = ubicazioneRepository
                .findByMagazzinoCodiceAndCorsiaAndColonnaAndPiano("MAG01", "A", "01", "01")
                .orElseThrow().getId();
    }

    @AfterEach
    void pulisci() {
        movimentoRepository.deleteAll(movimentoRepository.findByArticoloIdOrderByDataOraDesc(articoloId));
        giacenzaRepository.deleteAll(giacenzaRepository.trovaPerArticolo(articoloId));
        articoloRepository.deleteById(articoloId);
    }

    @Test
    void dueScarichiCompatibiliInParalleloPassanoEntrambi() throws Exception {
        registra(TipoMovimento.CARICO, "10");

        // 4 + 4 = 8: la merce basta per tutti e due
        List<String> esiti = inParallelo(2, () -> registra(TipoMovimento.SCARICO, "4"));

        assertThat(esiti).containsExactly("OK", "OK");
        assertThat(giacenzaSulDb()).isEqualByComparingTo("2");
        assertThat(numeroMovimenti()).isEqualTo(3);   // 1 carico + 2 scarichi
    }

    @Test
    void dueScarichiTroppoGrandiSoloUnoPassa() throws Exception {
        registra(TipoMovimento.CARICO, "10");

        // 6 + 6 = 12: la merce basta per uno solo
        List<String> esiti = inParallelo(2, () -> registra(TipoMovimento.SCARICO, "6"));

        assertThat(esiti).containsExactlyInAnyOrder("OK", "GiacenzaInsufficienteException");
        assertThat(giacenzaSulDb()).isEqualByComparingTo("4");
        assertThat(numeroMovimenti()).isEqualTo(2);   // 1 carico + 1 scarico
    }

    @Test
    void dueCarichiInUbicazioneVuotaCreanoUnaSolaGiacenza() throws Exception {
        // tutti e due cercano la giacenza, non la trovano e provano a crearla
        List<String> esiti = inParallelo(2, () -> registra(TipoMovimento.CARICO, "5"));

        assertThat(esiti).containsExactly("OK", "OK");
        assertThat(giacenzaRepository.trovaPerArticolo(articoloId)).hasSize(1);
        assertThat(giacenzaSulDb()).isEqualByComparingTo("10");
    }

    // ---------- metodi di aiuto ----------

    /**
     * Lancia la stessa operazione su N thread che partono insieme.
     * Restituisce per ogni thread "OK" oppure il nome dell'eccezione.
     */
    private List<String> inParallelo(int quanti, Runnable operazione) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(quanti);
        CountDownLatch via = new CountDownLatch(1);   // il "semaforo" di partenza

        List<Future<String>> risultati = new ArrayList<>();
        for (int i = 0; i < quanti; i++) {
            risultati.add(pool.submit(() -> {
                via.await();                 // ogni thread aspetta il via...
                try {
                    operazione.run();
                    return "OK";
                } catch (RuntimeException e) {
                    return e.getClass().getSimpleName();
                }
            }));
        }

        via.countDown();                     // ...e qui partono tutti insieme

        List<String> esiti = new ArrayList<>();
        for (Future<String> risultato : risultati) {
            esiti.add(risultato.get(30, TimeUnit.SECONDS));
        }
        pool.shutdown();
        return esiti;
    }

    private void registra(TipoMovimento tipo, String quantita) {
        Long origine = tipo == TipoMovimento.SCARICO ? a0101 : null;
        Long destinazione = tipo == TipoMovimento.CARICO ? a0101 : null;
        service.registra(new MovimentoRequest(tipo, articoloId, origine, destinazione,
                new BigDecimal(quantita), "Test concorrenza"));
    }

    private BigDecimal giacenzaSulDb() {
        return giacenzaRepository.findByArticoloIdAndUbicazioneId(articoloId, a0101)
                .orElseThrow().getQuantita();
    }

    private long numeroMovimenti() {
        return movimentoRepository.findByArticoloIdOrderByDataOraDesc(articoloId).size();
    }
}