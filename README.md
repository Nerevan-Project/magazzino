# Magazzino

API REST per la gestione di un magazzino, sviluppata con Spring Boot.
Progetto di studio: cresce lezione dopo lezione verso un'applicazione full stack per la logistica.

## Stack
- Java 21
- Spring Boot 3.5
- Maven (wrapper incluso)
- JUnit 5

## Avvio
```
.\mvnw.cmd spring-boot:run
```
L'applicazione parte su http://localhost:8080

## Endpoint
| Metodo | URL | Descrizione |
|---|---|---|
| GET | `/api/stato` | Stato dell'applicazione |

## Test
```
.\mvnw.cmd test
```