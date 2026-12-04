# Task 03 — Contratti API e test

**Stato: API core implementate; allineamento e copertura parziali.**

## API attuali

- `/api/auth`: CSRF, registrazione pending, login, profilo sessione e logout.
- `/api/admin/users`: elenco e creazione account, approvazione, permessi e stato.
- `/api/clienti`, `/api/fatture`, `/api/dipendenti`, `/api/contratti`, `/api/fornitori`: CRUD core; le liste accettano `pagina` e `dimensione`.
- Le fatture espongono endpoint separati per stato, pagamenti e storico.

I controller usano record DTO con validazione Jakarta. I service applicano le regole di dominio e le autorizzazioni; le entity JPA non sono il contratto pubblico delle API.

## Test presenti

- `SecurityIntegrationTests`: accesso anonimo, registrazione pending, login con CSRF, persistenza della sessione e endpoint health per readiness Compose.
- `InvoiceLifecycleTests`: transizioni fattura, pagamenti e annullamento.
- `ContrattoServiceTests`: associazione opzionale tra contratto di fornitura e fattura.
- `ApplicationTests`: avvio del contesto.

Verifica mirata eseguita in locale dopo l'aggiornamento: 5 test di sicurezza, nessun errore o fallimento.

```sh
cd gestionale
./mvnw -Dtest=SecurityIntegrationTests test
```

## Lavoro residuo

- Uniformare il payload degli errori HTTP e documentare sistematicamente i codici di risposta.
- Aggiungere test mirati CRUD per dipendenti, contratti e fornitori.
- Definire e testare API di import/export e allegati quando saranno implementate.
