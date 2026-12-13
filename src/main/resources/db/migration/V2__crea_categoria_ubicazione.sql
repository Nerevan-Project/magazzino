-- =====================================================================
-- V2: anagrafiche Categoria e Ubicazione + collegamento con Articolo
-- =====================================================================

-- 1) Tabella delle categorie merceologiche
CREATE TABLE categoria (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    codice       VARCHAR(10)  NOT NULL,
    descrizione  VARCHAR(50)  NOT NULL,
    CONSTRAINT pk_categoria PRIMARY KEY (id),
    CONSTRAINT uk_categoria_codice UNIQUE (codice)
) ENGINE=InnoDB;

-- 2) Tabella delle ubicazioni di magazzino (codice tipo corsia-campata-piano)
CREATE TABLE ubicazione (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    codice       VARCHAR(20)  NOT NULL,
    descrizione  VARCHAR(50)  NOT NULL,
    CONSTRAINT pk_ubicazione PRIMARY KEY (id),
    CONSTRAINT uk_ubicazione_codice UNIQUE (codice)
) ENGINE=InnoDB;

-- 3) Dati iniziali
INSERT INTO categoria (codice, descrizione) VALUES
    ('GEN',     'Generica'),
    ('MINUT',   'Minuteria e viteria'),
    ('IMBALLI', 'Materiale da imballo'),
    ('ELETTR',  'Materiale elettrico');

INSERT INTO ubicazione (codice, descrizione) VALUES
    ('A-01-01', 'Corsia A, campata 01, piano 01'),
    ('A-01-02', 'Corsia A, campata 01, piano 02'),
    ('B-01-01', 'Corsia B, campata 01, piano 01'),
    ('B-02-01', 'Corsia B, campata 02, piano 01');

-- 4) Nuove colonne su articolo (per ora tutte e due NULL)
ALTER TABLE articolo
    ADD COLUMN categoria_id  BIGINT NULL,
    ADD COLUMN ubicazione_id BIGINT NULL;

-- 5) Gli articoli già presenti finiscono nella categoria 'GEN'
UPDATE articolo
   SET categoria_id = (SELECT id FROM categoria WHERE codice = 'GEN');

-- 6) Ora la categoria diventa obbligatoria e aggiungiamo le chiavi esterne
ALTER TABLE articolo
    MODIFY COLUMN categoria_id BIGINT NOT NULL,
    ADD CONSTRAINT fk_articolo_categoria
        FOREIGN KEY (categoria_id) REFERENCES categoria (id),
    ADD CONSTRAINT fk_articolo_ubicazione
        FOREIGN KEY (ubicazione_id) REFERENCES ubicazione (id);