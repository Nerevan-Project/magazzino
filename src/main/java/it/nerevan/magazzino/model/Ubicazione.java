package it.nerevan.magazzino.model;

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
@Table(name = "ubicazione")
public class Ubicazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "magazzino_id", nullable = false)
    private Magazzino magazzino;

    @Column(nullable = false, length = 3)
    private String corsia;

    @Column(nullable = false, length = 3)
    private String colonna;

    @Column(nullable = false, length = 2)
    private String piano;

    protected Ubicazione() {
        // richiesto da JPA
    }

    public Ubicazione(Magazzino magazzino, String corsia, String colonna, String piano) {
        this.magazzino = magazzino;
        this.corsia = corsia;
        this.colonna = colonna;
        this.piano = piano;
    }

    /**
     * Etichetta leggibile, calcolata: non è salvata sul DB.
     * Esempio: "A-01-02" (corsia A, colonna 01, piano 02).
     */
    public String getCodice() {
        return corsia + "-" + colonna + "-" + piano;
    }

    public Long getId() {
        return id;
    }

    public Magazzino getMagazzino() {
        return magazzino;
    }

    public String getCorsia() {
        return corsia;
    }

    public String getColonna() {
        return colonna;
    }

    public String getPiano() {
        return piano;
    }
}