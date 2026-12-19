package it.nerevan.magazzino.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "movimento")
public class Movimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private TipoMovimento tipo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "articolo_id", nullable = false)
    private Articolo articolo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ubicazione_origine_id")
    private Ubicazione ubicazioneOrigine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ubicazione_destinazione_id")
    private Ubicazione ubicazioneDestinazione;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantita;

    @Column(nullable = false)
    private LocalDateTime dataOra;

    @Column(length = 100)
    private String causale;

    protected Movimento() {
        // richiesto da JPA
    }

    private Movimento(TipoMovimento tipo, Articolo articolo, Ubicazione origine,
                      Ubicazione destinazione, BigDecimal quantita, String causale) {
        this.tipo = tipo;
        this.articolo = articolo;
        this.ubicazioneOrigine = origine;
        this.ubicazioneDestinazione = destinazione;
        this.quantita = quantita;
        this.causale = causale;
        this.dataOra = LocalDateTime.now();
    }

    // "Metodi factory": un nome per ogni tipo, così non si può sbagliare
    // l'ordine o dimenticare un'ubicazione.

    public static Movimento carico(Articolo articolo, Ubicazione destinazione,
                                   BigDecimal quantita, String causale) {
        return new Movimento(TipoMovimento.CARICO, articolo, null, destinazione, quantita, causale);
    }

    public static Movimento scarico(Articolo articolo, Ubicazione origine,
                                    BigDecimal quantita, String causale) {
        return new Movimento(TipoMovimento.SCARICO, articolo, origine, null, quantita, causale);
    }

    public static Movimento trasferimento(Articolo articolo, Ubicazione origine, Ubicazione destinazione,
                                          BigDecimal quantita, String causale) {
        return new Movimento(TipoMovimento.TRASFERIMENTO, articolo, origine, destinazione, quantita, causale);
    }

    public Long getId() {
        return id;
    }

    public TipoMovimento getTipo() {
        return tipo;
    }

    public Articolo getArticolo() {
        return articolo;
    }

    public Ubicazione getUbicazioneOrigine() {
        return ubicazioneOrigine;
    }

    public Ubicazione getUbicazioneDestinazione() {
        return ubicazioneDestinazione;
    }

    public BigDecimal getQuantita() {
        return quantita;
    }

    public LocalDateTime getDataOra() {
        return dataOra;
    }

    public String getCausale() {
        return causale;
    }
}