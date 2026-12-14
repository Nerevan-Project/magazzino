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

    public Articolo getArticolo() {
        return articolo;
    }

    public Ubicazione getUbicazione() {
        return ubicazione;
    }

    public BigDecimal getQuantita() {
        return quantita;
    }
}