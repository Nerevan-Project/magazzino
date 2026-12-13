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
@Table(name = "articolo")
public class Articolo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String codice;

    @Column(nullable = false, length = 100)
    private String descrizione;

    @Column(nullable = false, length = 10)
    private String unitaMisura;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prezzo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ubicazione_id")
    private Ubicazione ubicazione;

    protected Articolo() {
        // richiesto da JPA
    }

    public Articolo(String codice, String descrizione, String unitaMisura, BigDecimal prezzo,
                    Categoria categoria) {
        this.codice = codice;
        this.descrizione = descrizione;
        this.unitaMisura = unitaMisura;
        this.prezzo = prezzo;
        this.categoria = categoria;
    }

    public Long getId() {
        return id;
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(String codice) {
        this.codice = codice;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public String getUnitaMisura() {
        return unitaMisura;
    }

    public void setUnitaMisura(String unitaMisura) {
        this.unitaMisura = unitaMisura;
    }

    public BigDecimal getPrezzo() {
        return prezzo;
    }

    public void setPrezzo(BigDecimal prezzo) {
        this.prezzo = prezzo;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Ubicazione getUbicazione() {
        return ubicazione;
    }

    public void setUbicazione(Ubicazione ubicazione) {
        this.ubicazione = ubicazione;
    }
}