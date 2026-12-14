-- =====================================================================
-- V3: modello WMS
--   - nuova anagrafica MAGAZZINO
--   - UBICAZIONE = magazzino + corsia + colonna + piano (niente codice libero)
--   - GIACENZA = quanta merce di un articolo c'è in un'ubicazione
--   - l'articolo non ha più un'ubicazione fissa
-- =====================================================================

-- 1) Anagrafica magazzini
CREATE TABLE magazzino (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    codice       VARCHAR(10)  NOT NULL,
    descrizione  VARCHAR(50)  NOT NULL,
    CONSTRAINT pk_magazzino PRIMARY KEY (id),
    CONSTRAINT uk_magazzino_codice UNIQUE (codice)
) ENGINE=InnoDB;

INSERT INTO magazzino (codice, descrizione) VALUES
    ('MAG01', 'Magazzino centrale'),
    ('MAG02', 'Deposito esterno');

-- 2) Ubicazione: nuove colonne, all'inizio NULL perché le righe esistono già
ALTER TABLE ubicazione
    ADD COLUMN magazzino_id BIGINT     NULL,
    ADD COLUMN corsia       VARCHAR(3) NULL,
    ADD COLUMN colonna      VARCHAR(3) NULL,
    ADD COLUMN piano        VARCHAR(2) NULL;

-- 3) Le 4 ubicazioni di V2 vanno nel magazzino centrale.
--    Il vecchio codice 'A-01-02' viene spezzato nei tre pezzi.
UPDATE ubicazione
   SET magazzino_id = (SELECT id FROM magazzino WHERE codice = 'MAG01'),
       corsia       = SUBSTRING_INDEX(codice, '-', 1),
       colonna      = SUBSTRING_INDEX(SUBSTRING_INDEX(codice, '-', 2), '-', -1),
       piano        = SUBSTRING_INDEX(codice, '-', -1);

-- 4) L'articolo non ha più un'ubicazione fissa: la posizione della merce
--    la dice la giacenza. Prima la FK, poi la colonna.
ALTER TABLE articolo DROP FOREIGN KEY fk_articolo_ubicazione;
ALTER TABLE articolo DROP COLUMN ubicazione_id;

-- 5) Ubicazione: colonne obbligatorie, via codice e descrizione,
--    UNIQUE composto sulla posizione fisica e FK verso magazzino
ALTER TABLE ubicazione
    MODIFY COLUMN magazzino_id BIGINT     NOT NULL,
    MODIFY COLUMN corsia       VARCHAR(3) NOT NULL,
    MODIFY COLUMN colonna      VARCHAR(3) NOT NULL,
    MODIFY COLUMN piano        VARCHAR(2) NOT NULL,
    DROP INDEX uk_ubicazione_codice,
    DROP COLUMN codice,
    DROP COLUMN descrizione,
    ADD CONSTRAINT uk_ubicazione_posizione UNIQUE (magazzino_id, corsia, colonna, piano),
    ADD CONSTRAINT fk_ubicazione_magazzino FOREIGN KEY (magazzino_id) REFERENCES magazzino (id);

-- 6) Qualche ubicazione nel deposito esterno
INSERT INTO ubicazione (magazzino_id, corsia, colonna, piano)
SELECT m.id, 'A', '01', '01' FROM magazzino m WHERE m.codice = 'MAG02'
UNION ALL
SELECT m.id, 'A', '01', '02' FROM magazzino m WHERE m.codice = 'MAG02';

-- 7) Giacenza: una riga per ogni coppia articolo + ubicazione
CREATE TABLE giacenza (
    id             BIGINT         NOT NULL AUTO_INCREMENT,
    articolo_id    BIGINT         NOT NULL,
    ubicazione_id  BIGINT         NOT NULL,
    quantita       DECIMAL(12,3)  NOT NULL DEFAULT 0,
    versione       BIGINT         NOT NULL DEFAULT 0,
    CONSTRAINT pk_giacenza PRIMARY KEY (id),
    CONSTRAINT uk_giacenza_articolo_ubicazione UNIQUE (articolo_id, ubicazione_id),
    CONSTRAINT fk_giacenza_articolo   FOREIGN KEY (articolo_id)   REFERENCES articolo (id),
    CONSTRAINT fk_giacenza_ubicazione FOREIGN KEY (ubicazione_id) REFERENCES ubicazione (id),
    CONSTRAINT ck_giacenza_quantita   CHECK (quantita >= 0)
) ENGINE=InnoDB;