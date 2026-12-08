package it.nerevan.magazzino.model;

import java.math.BigDecimal;

public class Articolo {

    private Long id;
    private String codice;
    private String descrizione;
    private String unitaMisura;
    private BigDecimal prezzo;

    public Articolo(Long id, String codice, String descrizione, String unitaMisura, BigDecimal prezzo) {
        this.id = id;
        this.codice = codice;
        this.descrizione = descrizione;
        this.unitaMisura = unitaMisura;
        this.prezzo = prezzo;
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
}