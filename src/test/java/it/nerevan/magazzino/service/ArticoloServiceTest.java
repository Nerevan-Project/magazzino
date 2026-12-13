package it.nerevan.magazzino.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import it.nerevan.magazzino.dto.ArticoloRequest;
import it.nerevan.magazzino.dto.ArticoloResponse;
import it.nerevan.magazzino.dto.PaginaResponse;
import it.nerevan.magazzino.exception.ArticoloNonTrovatoException;
import it.nerevan.magazzino.exception.CodiceArticoloDuplicatoException;
import it.nerevan.magazzino.exception.RiferimentoNonValidoException;
import it.nerevan.magazzino.repository.CategoriaRepository;
import it.nerevan.magazzino.repository.UbicazioneRepository;

@SpringBootTest
@Transactional
class ArticoloServiceTest {

    private static final Long ID_INESISTENTE = 999_999L;
    private static final Pageable PRIMA_PAGINA = PageRequest.of(0, 20);

    @Autowired
    private ArticoloService service;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UbicazioneRepository ubicazioneRepository;

    private Long idCategoriaImballi;
    private Long idUbicazioneA0101;

    @BeforeEach
    void leggiDatiDiRiferimento() {
        // categorie e ubicazioni arrivano dalla migrazione V2: cerco gli id per codice
        idCategoriaImballi = categoriaRepository.findByCodice("IMBALLI").orElseThrow().getId();
        idUbicazioneA0101 = ubicazioneRepository.findByCodice("A-01-01").orElseThrow().getId();
    }

    private ArticoloRequest richiesta(String codice) {
        return new ArticoloRequest(codice, "Pallet EPAL 80x120", "PZ", new BigDecimal("12.50"),
                idCategoriaImballi, null);
    }

    @Test
    void creaAssegnaIdERestituisceIDati() {
        ArticoloResponse creato = service.crea(richiesta("TST-001"));

        assertThat(creato.id()).isNotNull().isPositive();
        assertThat(creato.codice()).isEqualTo("TST-001");
        assertThat(creato.descrizione()).isEqualTo("Pallet EPAL 80x120");
        assertThat(creato.unitaMisura()).isEqualTo("PZ");
        assertThat(creato.prezzo()).isEqualByComparingTo("12.50");
        assertThat(creato.categoriaCodice()).isEqualTo("IMBALLI");
        assertThat(creato.ubicazioneCodice()).isNull();
    }

     @Test
    void cercaSenzaFiltriContaAncheIDatiNuovi() {
        long prima = service.cerca(null, null, PRIMA_PAGINA).totaleElementi();

        service.crea(richiesta("TST-001"));
        service.crea(richiesta("TST-002"));

        assertThat(service.cerca(null, null, PRIMA_PAGINA).totaleElementi()).isEqualTo(prima + 2);
    }

    @Test
    void cercaPerTestoTrovaSiaNelCodiceCheNellaDescrizione() {
        service.crea(richiesta("TST-001"));
        service.crea(new ArticoloRequest("TST-002", "Reggetta TSTXYZ", "RT", new BigDecimal("3.00"),
                idCategoriaImballi, null));

        // "tst-00" è nel codice di entrambi (e il confronto non distingue maiuscole/minuscole)
        assertThat(service.cerca("tst-00", null, PRIMA_PAGINA).totaleElementi()).isEqualTo(2);
        // "tstxyz" è solo nella descrizione del secondo
        PaginaResponse<ArticoloResponse> risultato = service.cerca("tstxyz", null, PRIMA_PAGINA);
        assertThat(risultato.contenuto())
                .extracting(ArticoloResponse::codice)
                .containsExactly("TST-002");
    }

    @Test
    void cercaPerCategoriaFiltraSoloQuellaCategoria() {
        service.crea(richiesta("TST-001"));   // categoria IMBALLI

        assertThat(service.cerca("TST-", "IMBALLI", PRIMA_PAGINA).totaleElementi()).isEqualTo(1);
        assertThat(service.cerca("TST-", "MINUT", PRIMA_PAGINA).totaleElementi()).isZero();
    }

    @Test
    void cercaRispettaDimensioneDellaPaginaEOrdinamento() {
        service.crea(richiesta("TST-003"));
        service.crea(richiesta("TST-001"));
        service.crea(richiesta("TST-002"));

        PaginaResponse<ArticoloResponse> pagina0 =
                service.cerca("TST-", null, PageRequest.of(0, 2, Sort.by("codice")));

        assertThat(pagina0.contenuto())
                .extracting(ArticoloResponse::codice)
                .containsExactly("TST-001", "TST-002");
        assertThat(pagina0.pagina()).isZero();
        assertThat(pagina0.dimensione()).isEqualTo(2);
        assertThat(pagina0.totaleElementi()).isEqualTo(3);
        assertThat(pagina0.totalePagine()).isEqualTo(2);

        PaginaResponse<ArticoloResponse> pagina1 =
                service.cerca("TST-", null, PageRequest.of(1, 2, Sort.by("codice")));

        assertThat(pagina1.contenuto())
                .extracting(ArticoloResponse::codice)
                .containsExactly("TST-003");
    }

    @Test
    void trovaPerIdEsistenteRestituisceLArticolo() {
        ArticoloResponse creato = service.crea(richiesta("TST-001"));

        ArticoloResponse trovato = service.trovaPerId(creato.id());

        assertThat(trovato.codice()).isEqualTo("TST-001");
    }

    @Test
    void trovaPerIdInesistenteLanciaEccezione() {
        assertThatThrownBy(() -> service.trovaPerId(ID_INESISTENTE))
                .isInstanceOf(ArticoloNonTrovatoException.class)
                .hasMessage("Articolo con id 999999 non trovato");
    }

    @Test
    void aggiornaModificaIDati() {
        ArticoloResponse creato = service.crea(richiesta("TST-001"));
        ArticoloRequest modifica = new ArticoloRequest("TST-001", "Pallet EPAL usato", "PZ",
                new BigDecimal("8.00"), idCategoriaImballi, idUbicazioneA0101);

        ArticoloResponse aggiornato = service.aggiorna(creato.id(), modifica);

        assertThat(aggiornato.id()).isEqualTo(creato.id());
        assertThat(aggiornato.descrizione()).isEqualTo("Pallet EPAL usato");
        assertThat(aggiornato.prezzo()).isEqualByComparingTo("8.00");
        assertThat(aggiornato.ubicazioneCodice()).isEqualTo("A-01-01");
    }

    @Test
    void aggiornaInesistenteLanciaEccezione() {
        assertThatThrownBy(() -> service.aggiorna(ID_INESISTENTE, richiesta("TST-001")))
                .isInstanceOf(ArticoloNonTrovatoException.class);
    }

    @Test
    void eliminaRimuoveLArticolo() {
        ArticoloResponse creato = service.crea(richiesta("TST-001"));

        service.elimina(creato.id());

        assertThatThrownBy(() -> service.trovaPerId(creato.id()))
                .isInstanceOf(ArticoloNonTrovatoException.class);
    }

    @Test
    void eliminaInesistenteLanciaEccezione() {
        assertThatThrownBy(() -> service.elimina(ID_INESISTENTE))
                .isInstanceOf(ArticoloNonTrovatoException.class);
    }

    @Test
    void creaConCodiceGiaUsatoLanciaEccezione() {
        service.crea(richiesta("TST-001"));

        assertThatThrownBy(() -> service.crea(richiesta("TST-001")))
                .isInstanceOf(CodiceArticoloDuplicatoException.class)
                .hasMessage("Esiste già un articolo con codice TST-001");
    }

    @Test
    void creaConCodiceUgualeMaInMinuscoloLanciaEccezione() {
        service.crea(richiesta("TST-001"));

        assertThatThrownBy(() -> service.crea(richiesta("tst-001")))
                .isInstanceOf(CodiceArticoloDuplicatoException.class);
    }

    @Test
    void aggiornaConCodiceDiUnAltroArticoloLanciaEccezione() {
        service.crea(richiesta("TST-001"));
        ArticoloResponse secondo = service.crea(richiesta("TST-002"));

        assertThatThrownBy(() -> service.aggiorna(secondo.id(), richiesta("TST-001")))
                .isInstanceOf(CodiceArticoloDuplicatoException.class);
    }

    @Test
    void creaConCategoriaInesistenteLanciaEccezione() {
        ArticoloRequest request = new ArticoloRequest("TST-001", "Pallet EPAL 80x120", "PZ",
                new BigDecimal("12.50"), ID_INESISTENTE, null);

        assertThatThrownBy(() -> service.crea(request))
                .isInstanceOf(RiferimentoNonValidoException.class)
                .hasMessage("Categoria con id 999999 inesistente");
    }

    @Test
    void creaConUbicazioneInesistenteLanciaEccezione() {
        ArticoloRequest request = new ArticoloRequest("TST-001", "Pallet EPAL 80x120", "PZ",
                new BigDecimal("12.50"), idCategoriaImballi, ID_INESISTENTE);

        assertThatThrownBy(() -> service.crea(request))
                .isInstanceOf(RiferimentoNonValidoException.class)
                .hasMessage("Ubicazione con id 999999 inesistente");
    }
}