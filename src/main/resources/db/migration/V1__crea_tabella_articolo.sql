CREATE TABLE articolo (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    codice        VARCHAR(20)   NOT NULL,
    descrizione   VARCHAR(100)  NOT NULL,
    unita_misura  VARCHAR(10)   NOT NULL,
    prezzo        DECIMAL(10,2) NOT NULL,
    CONSTRAINT pk_articolo PRIMARY KEY (id),
    CONSTRAINT uk_articolo_codice UNIQUE (codice)
) ENGINE=InnoDB;