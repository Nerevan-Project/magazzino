-- =====================================================================
-- V5: utenti dell'applicazione
--   password = impronta BCrypt (60 caratteri), MAI la password in chiaro
-- =====================================================================

CREATE TABLE utente (
    id        BIGINT        NOT NULL AUTO_INCREMENT,
    username  VARCHAR(50)   NOT NULL,
    password  VARCHAR(100)  NOT NULL,
    ruolo     VARCHAR(20)   NOT NULL,
    attivo    BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_utente PRIMARY KEY (id),
    CONSTRAINT uk_utente_username UNIQUE (username),
    CONSTRAINT ck_utente_ruolo CHECK (ruolo IN ('ADMIN', 'MAGAZZINIERE'))
) ENGINE=InnoDB;