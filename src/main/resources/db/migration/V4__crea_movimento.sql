-- =====================================================================
-- V4: storico dei MOVIMENTI di magazzino
--   CARICO        = merce che entra   (solo ubicazione di destinazione)
--   SCARICO       = merce che esce    (solo ubicazione di origine)
--   TRASFERIMENTO = merce che si sposta (origine e destinazione, diverse)
-- Un movimento non si modifica e non si cancella: è il "giornale" del
-- magazzino. La giacenza è il saldo, il movimento è la riga di prima nota.
-- =====================================================================

CREATE TABLE movimento (
    id                          BIGINT         NOT NULL AUTO_INCREMENT,
    tipo                        VARCHAR(15)    NOT NULL,
    articolo_id                 BIGINT         NOT NULL,
    ubicazione_origine_id       BIGINT         NULL,
    ubicazione_destinazione_id  BIGINT         NULL,
    quantita                    DECIMAL(12,3)  NOT NULL,
    data_ora                    DATETIME(6)    NOT NULL,
    causale                     VARCHAR(100)   NULL,
    CONSTRAINT pk_movimento PRIMARY KEY (id),
    CONSTRAINT fk_movimento_articolo     FOREIGN KEY (articolo_id)                REFERENCES articolo (id),
    CONSTRAINT fk_movimento_origine      FOREIGN KEY (ubicazione_origine_id)      REFERENCES ubicazione (id),
    CONSTRAINT fk_movimento_destinazione FOREIGN KEY (ubicazione_destinazione_id) REFERENCES ubicazione (id),
    CONSTRAINT ck_movimento_tipo         CHECK (tipo IN ('CARICO', 'SCARICO', 'TRASFERIMENTO')),
    CONSTRAINT ck_movimento_quantita     CHECK (quantita > 0),
    -- ogni tipo ha le "sue" ubicazioni: ultima difesa se il codice Java sbaglia
    CONSTRAINT ck_movimento_ubicazioni   CHECK (
           (tipo = 'CARICO'        AND ubicazione_origine_id IS NULL     AND ubicazione_destinazione_id IS NOT NULL)
        OR (tipo = 'SCARICO'       AND ubicazione_origine_id IS NOT NULL AND ubicazione_destinazione_id IS NULL)
        OR (tipo = 'TRASFERIMENTO' AND ubicazione_origine_id IS NOT NULL AND ubicazione_destinazione_id IS NOT NULL
                                   AND ubicazione_origine_id <> ubicazione_destinazione_id)
    )
) ENGINE=InnoDB;

-- la ricerca tipica: "dammi i movimenti di questo articolo, dal più recente"
CREATE INDEX ix_movimento_articolo_data ON movimento (articolo_id, data_ora);