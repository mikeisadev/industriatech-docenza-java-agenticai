# Task 01 — Backend CRUD

**Stato: CRUD core implementato.**

## Struttura

Entity, repository, service e controller separati per clienti, fatture, dipendenti, contratti, fornitori, pagamenti, storico e utenti. I payload API sono record DTO validati; i controller delegano le regole ai service.

## Endpoint core

- Autenticazione: `/api/auth`.
- Amministrazione account: `/api/admin/users`.
- Risorse gestionali: `/api/clienti`, `/api/fatture`, `/api/dipendenti`, `/api/contratti`, `/api/fornitori`.
- Le liste supportano `pagina` (default 0) e `dimensione` (default 20, massimo 100).
- Fatture: pagamenti, storico e transizione di stato sono endpoint separati.
- L'eliminazione cliente archivia; l'eliminazione fattura annulla quando la transizione è consentita.

## Verifiche e limiti

I test per sicurezza, ciclo fatture e collegamento contratto-fattura sono documentati in [Task 03](./03-api-test.md). Copertura CRUD completa per tutte le entity, allegati e import/export restano da aggiungere.
