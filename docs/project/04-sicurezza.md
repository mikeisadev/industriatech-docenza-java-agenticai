# Task 04 — Sicurezza

**Stato: baseline implementata per sviluppo locale; non certificata per dati reali.**

## Misure presenti

- Password degli utenti hashate con BCrypt; nessuna password viene restituita dalle API.
- Sessioni HTTP con login/logout server-side e protezione CSRF tramite cookie e header `X-XSRF-TOKEN`.
- Registrazioni pubbliche in stato `PENDING`; login negato fino all'approvazione admin.
- Ruoli `ADMIN` ed `EDITOR`; gli endpoint admin sono protetti dal ruolo e i permessi editor sono persistiti per risorsa/azione.
- Accesso editor negato per default, salvo la visualizzazione minima approvata di nome/cognome dipendente.
- Admin iniziale configurato da variabili d'ambiente; non inserire credenziali reali nei file versionati.
- CORS limitato alle origini locali Vite. In Compose, il proxy same-origin evita CORS per il normale flusso browser.

## Verifiche

```sh
cd gestionale
./mvnw -Dtest=SecurityIntegrationTests test
```

Il test copre i flussi principali ma non sostituisce una valutazione di sicurezza. Prima di usare dati reali servono revisione di sessione/cookie, configurazione TLS, gestione operativa dei segreti, policy di conservazione e verifica indipendente dei permessi.
