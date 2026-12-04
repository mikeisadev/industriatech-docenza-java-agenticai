# Lezione 01 — Architettura e flusso di una richiesta

## Obiettivo

Capire come una richiesta dal browser raggiunge il database e perché il backend è diviso in livelli.

## Mappa del codice

Nel package `com.industriatech.gestionale`:

```text
entity       oggetti persistiti con JPA
repository   accesso ai dati con Spring Data
service      casi d'uso e regole applicative
controller   endpoint HTTP e risposte
```

Il percorso è:

```text
Browser → Controller → Service → Repository → Hibernate/JPA → MariaDB
        ← JSON      ← regole  ← dati       ←───────────────
```

## Responsabilità

- Il **controller** traduce HTTP in una chiamata Java e seleziona la risposta HTTP.
- Il **service** coordina il caso d'uso, i controlli e le transazioni.
- Il **repository** legge e salva i dati.
- L'**entity** descrive la struttura persistita.

Separare questi compiti riduce l'accoppiamento: cambiare la query non dovrebbe richiedere di riscrivere il contratto HTTP.

## Da seguire nel codice

Per seguire una lettura cliente, parti da `ClienteController.ottieniCliente`, passa a `ClienteService.findById` e osserva la chiamata `ClienteRepository.findById`. Per capire l'avvio Spring, guarda `Application.java`.

La guida descrive l'architettura presente, non certifica che tutte le regole applicative siano state definite.
