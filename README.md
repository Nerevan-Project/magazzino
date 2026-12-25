# Magazzino

API REST per la gestione di un magazzino, sviluppata con Spring Boot.
Progetto di studio: cresce lezione dopo lezione verso un'applicazione full stack per la logistica.

## Funzionalità
- Anagrafica articoli con categorie, ricerca, filtri e paginazione
- Giacenze per ubicazione (magazzino, corsia, colonna, piano)
- Movimenti di carico, scarico e trasferimento, con giacenza mai negativa
- Gestione della concorrenza: lock ottimistico e nuovi tentativi automatici
- Autenticazione e permessi per ruolo con Spring Security
- Errori in formato standard Problem Details

## Stack
- Java 21, Spring Boot 3.5 (Web, Data JPA, Validation, Security)
- MariaDB, Flyway
- JUnit 5, Mockito, Testcontainers
- Maven (wrapper incluso)

## Avvio
Serve MariaDB su `localhost:3306` con database, utente e password `magazzino`.
Le tabelle vengono create da Flyway al primo avvio.

```
.\mvnw.cmd spring-boot:run
```

L'applicazione parte su http://localhost:8080

Al primo avvio vengono creati due utenti di prova, `admin` e `mario`.
Le password sono in `application.properties` e valgono solo per lo sviluppo.

## Endpoint
| Metodo | URL | Descrizione | Chi può |
|---|---|---|---|
| GET | `/api/stato` | Stato dell'applicazione | tutti |
| GET | `/api/utenti/io` | Utente collegato e ruoli | autenticati |
| GET | `/api/articoli` | Ricerca paginata | autenticati |
| GET | `/api/articoli/{id}` | Dettaglio articolo | autenticati |
| GET | `/api/articoli/{id}/giacenze` | Giacenze dell'articolo | autenticati |
| POST | `/api/articoli` | Nuovo articolo | ADMIN |
| PUT | `/api/articoli/{id}` | Modifica articolo | ADMIN |
| DELETE | `/api/articoli/{id}` | Elimina articolo | ADMIN |
| POST | `/api/movimenti` | Carico, scarico, trasferimento | ADMIN, MAGAZZINIERE |

## Test
Serve Docker acceso: i test usano un MariaDB temporaneo.

```
.\mvnw.cmd test
```