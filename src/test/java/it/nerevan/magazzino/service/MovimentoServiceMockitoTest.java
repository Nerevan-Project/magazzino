package it.nerevan.magazzino.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import it.nerevan.magazzino.dto.MovimentoRequest;
import it.nerevan.magazzino.dto.MovimentoResponse;
import it.nerevan.magazzino.exception.GiacenzaInsufficienteException;
import it.nerevan.magazzino.exception.MovimentoNonValidoException;
import it.nerevan.magazzino.exception.RiferimentoNonValidoException;
import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.model.Categoria;
import it.nerevan.magazzino.model.Giacenza;
import it.nerevan.magazzino.model.Magazzino;
import it.nerevan.magazzino.model.Movimento;
import it.nerevan.magazzino.model.TipoMovimento;
import it.nerevan.magazzino.model.Ubicazione;
import it.nerevan.magazzino.repository.ArticoloRepository;
import it.nerevan.magazzino.repository.GiacenzaRepository;
import it.nerevan.magazzino.repository.MovimentoRepository;
import it.nerevan.magazzino.repository.UbicazioneRepository;

/**
 * Test UNITARIO del MovimentoService: niente Spring, niente database, niente Docker.
 * I repository sono finti (mock) e decidiamo noi cosa rispondono.
 */
@ExtendWith(MockitoExtension.class)
class MovimentoServiceMockitoTest {

    @Mock
    private MovimentoRepository movimentoRepository;

    @Mock
    private GiacenzaRepository giacenzaRepository;

    @Mock
    private ArticoloRepository articoloRepository;

    @Mock
    private UbicazioneRepository ubicazioneRepository;

    @InjectMocks
    private MovimentoService service;

    @Captor
    private ArgumentCaptor<Movimento> movimentoCaptor;

    private Articolo articolo;
    private Ubicazione a0101;
    private Ubicazione a0102;

    @BeforeEach
    void preparaDati() {
        // oggetti VERI, creati con new: nessun database dietro
        articolo = new Articolo("ART-001", "Articolo di prova", "PZ", new BigDecimal("1.00"),
                new Categoria("GEN", "Generico"));
        ReflectionTestUtils.setField(articolo, "id", 1L);   // l'id di solito lo mette il DB

        Magazzino centrale = new Magazzino("MAG01", "Magazzino centrale");
        a0101 = new Ubicazione(centrale, "A", "01", "01");
        ReflectionTestUtils.setField(a0101, "id", 10L);
        a0102 = new Ubicazione(centrale, "A", "01", "02");
        ReflectionTestUtils.setField(a0102, "id", 11L);
    }

    // ---------- casi che vanno a buon fine ----------

    @Test
    void caricoInUbicazioneVuotaCreaLaGiacenzaESalvaIlMovimento() {
        when(articoloRepository.findById(1L)).thenReturn(Optional.of(articolo));
        when(ubicazioneRepository.findById(10L)).thenReturn(Optional.of(a0101));
        when(giacenzaRepository.findByArticoloIdAndUbicazioneId(1L, 10L)).thenReturn(Optional.empty());
        when(giacenzaRepository.save(any(Giacenza.class))).then(returnsFirstArg());
        when(movimentoRepository.save(any(Movimento.class))).then(returnsFirstArg());

        MovimentoResponse risposta = service.registra(richiesta(TipoMovimento.CARICO, null, 10L, "10"));

        // la risposta è costruita bene
        assertThat(risposta.tipo()).isEqualTo(TipoMovimento.CARICO);
        assertThat(risposta.codiceArticolo()).isEqualTo("ART-001");
        assertThat(risposta.ubicazioneDestinazione()).isEqualTo("MAG01 A-01-01");

        // la nuova giacenza è stata salvata e poi caricata a 10
        ArgumentCaptor<Giacenza> giacenzaCaptor = ArgumentCaptor.forClass(Giacenza.class);
        verify(giacenzaRepository).save(giacenzaCaptor.capture());
        assertThat(giacenzaCaptor.getValue().getQuantita()).isEqualByComparingTo("10");

        // e il movimento è stato salvato con i dati giusti
        verify(movimentoRepository).save(movimentoCaptor.capture());
        assertThat(movimentoCaptor.getValue().getUbicazioneDestinazione()).isSameAs(a0101);
        assertThat(movimentoCaptor.getValue().getQuantita()).isEqualByComparingTo("10");
    }

    @Test
    void trasferimentoAggiornaLeDueGiacenzeSenzaChiamareSave() {
        Giacenza origine = new Giacenza(articolo, a0101, new BigDecimal("10"));
        Giacenza destinazione = new Giacenza(articolo, a0102, new BigDecimal("2"));

        when(articoloRepository.findById(1L)).thenReturn(Optional.of(articolo));
        when(ubicazioneRepository.findById(10L)).thenReturn(Optional.of(a0101));
        when(ubicazioneRepository.findById(11L)).thenReturn(Optional.of(a0102));
        when(giacenzaRepository.findByArticoloIdAndUbicazioneId(1L, 10L)).thenReturn(Optional.of(origine));
        when(giacenzaRepository.findByArticoloIdAndUbicazioneId(1L, 11L)).thenReturn(Optional.of(destinazione));
        when(movimentoRepository.save(any(Movimento.class))).then(returnsFirstArg());

        service.registra(richiesta(TipoMovimento.TRASFERIMENTO, 10L, 11L, "3"));

        assertThat(origine.getQuantita()).isEqualByComparingTo("7");
        assertThat(destinazione.getQuantita()).isEqualByComparingTo("5");

        // le giacenze esistenti NON passano da save(): ci pensa il dirty checking al commit
        verify(giacenzaRepository, never()).save(any());
    }

    // ---------- casi di errore ----------

    @Test
    void scaricoSenzaGiacenzaLanciaGiacenzaInsufficienteENonSalvaNiente() {
        when(articoloRepository.findById(1L)).thenReturn(Optional.of(articolo));
        when(ubicazioneRepository.findById(10L)).thenReturn(Optional.of(a0101));
        when(giacenzaRepository.findByArticoloIdAndUbicazioneId(1L, 10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registra(richiesta(TipoMovimento.SCARICO, 10L, null, "5")))
                .isInstanceOf(GiacenzaInsufficienteException.class)
                .hasMessageContaining("disponibile 0, richiesta 5");

        verify(movimentoRepository, never()).save(any());
    }

    @Test
    void articoloInesistenteLanciaRiferimentoNonValido() {
        when(articoloRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registra(richiesta(TipoMovimento.CARICO, null, 10L, "5")))
                .isInstanceOf(RiferimentoNonValidoException.class);

        verifyNoInteractions(ubicazioneRepository, giacenzaRepository, movimentoRepository);
    }

    @Test
    void caricoConUbicazioneDiOrigineVieneRifiutatoPrimaDiToccareIlDatabase() {
        assertThatThrownBy(() -> service.registra(richiesta(TipoMovimento.CARICO, 10L, 11L, "5")))
                .isInstanceOf(MovimentoNonValidoException.class)
                .hasMessage("Un carico richiede solo l'ubicazione di destinazione");

        // nessun repository è stato chiamato: la verifica avviene subito
        verifyNoInteractions(articoloRepository, ubicazioneRepository, giacenzaRepository, movimentoRepository);
    }

    // ---------- metodo di aiuto ----------

    private MovimentoRequest richiesta(TipoMovimento tipo, Long origine, Long destinazione, String quantita) {
        return new MovimentoRequest(tipo, 1L, origine, destinazione, new BigDecimal(quantita), "Test Mockito");
    }
}