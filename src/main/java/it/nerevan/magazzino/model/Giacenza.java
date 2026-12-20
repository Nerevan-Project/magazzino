package it.nerevan.magazzino.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import it.nerevan.magazzino.exception.GiacenzaInsufficienteException;

@Entity
@Table(name = "giacenza")
public class Giacenza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "articolo_id", nullable = false)
    private Articolo articolo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ubicazione_id", nullable = false)
    private Ubicazione ubicazione;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantita;

    @Version
    @Column(nullable = false)
    private Long versione;

    protected Giacenza() {
        // richiesto da JPA
    }

    public Giacenza(Articolo articolo, Ubicazione ubicazione, BigDecimal quantita) {
        this.articolo = articolo;
        this.ubicazione = ubicazione;
        this.quantita = quantita;
    }

    public Long getId() {
        return id;
    }

        /**
     * Aggiunge merce. La quantità deve essere positiva.
     */
    public void carica(BigDecimal qta) {
        verificaPositiva(qta);
        this.quantita = this.quantita.add(qta);
    }

    /**
     * Toglie merce. Regola di business: la giacenza non può mai andare sotto zero.
     */
    public void scarica(BigDecimal qta) {
        verificaPositiva(qta);
        if (this.quantita.compareTo(qta) < 0) {
            throw new GiacenzaInsufficienteException(articolo.getCodice(),
                    ubicazione.getMagazzino().getCodice() + " " + ubicazione.getCodice(),
                    this.quantita, qta);
        }
        this.quantita = this.quantita.subtract(qta);
    }

    private static void verificaPositiva(BigDecimal qta) {
        if (qta == null || qta.signum() <= 0) {
            throw new IllegalArgumentException("La quantità deve essere maggiore di zero");
        }
    }


    public Articolo getArticolo() {
        return articolo;
    }

    public Ubicazione getUbicazione() {
        return ubicazione;
    }

    public BigDecimal getQuantita() {
        return quantita;
    }

    public Long getVersione() {
        return versione;
    }
}