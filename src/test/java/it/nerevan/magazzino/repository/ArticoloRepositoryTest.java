package it.nerevan.magazzino.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.springframework.context.annotation.Import;

import it.nerevan.magazzino.TestcontainersConfiguration;
import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import it.nerevan.magazzino.model.Articolo;
import it.nerevan.magazzino.model.Categoria;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class ArticoloRepositoryTest {

    @Autowired
    private ArticoloRepository repository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    private Categoria categoriaGenerica;

    @BeforeEach
    void leggiCategoria() {
        categoriaGenerica = categoriaRepository.findByCodice("GEN").orElseThrow();
    }

    private Articolo articolo(String codice) {
        return new Articolo(codice, "Articolo di test", "PZ", new BigDecimal("1.00"), categoriaGenerica);
    }

    @Test
    void existsByCodiceIgnoreCaseTrovaIlCodiceAncheInMinuscolo() {
        repository.save(articolo("TST-REPO-1"));

        assertThat(repository.existsByCodiceIgnoreCase("tst-repo-1")).isTrue();
        assertThat(repository.existsByCodiceIgnoreCase("TST-NON-ESISTE")).isFalse();
    }

    @Test
    void existsByCodiceIgnoreCaseAndIdNotEscludeLArticoloStesso() {
        Articolo primo = repository.save(articolo("TST-REPO-1"));
        Articolo secondo = repository.save(articolo("TST-REPO-2"));

        // il codice è del primo: escludendo il primo, non c'è nessun altro
        assertThat(repository.existsByCodiceIgnoreCaseAndIdNot("TST-REPO-1", primo.getId())).isFalse();
        // escludendo il secondo, il codice risulta già usato (dal primo)
        assertThat(repository.existsByCodiceIgnoreCaseAndIdNot("TST-REPO-1", secondo.getId())).isTrue();
    }

    @Test
    void vincoloUniqueImpedisceCodiciDuplicatiAncheConMaiuscoleDiverse() {
        repository.saveAndFlush(articolo("TST-REPO-3"));

        assertThatThrownBy(() -> repository.saveAndFlush(articolo("tst-repo-3")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}