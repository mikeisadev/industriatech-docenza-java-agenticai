# Stato di implementazione

`PLAN.md` è la fonte di verità per requisiti, approvazioni e limiti di prodotto. Questo indice descrive lo stato del codice e non dichiara il sistema pronto per dati reali o produzione.

## Task

| Task | Stato | Note |
|---|---|---|
| [00 — Docker](./00-docker.md) | Ambiente locale verificato | Build delle immagini, avvio di backend e frontend statico e proxy API controllati; non equivale a verifica per produzione. |
| [01 — Backend CRUD](./01-backend-crud.md) | Core implementato | CRUD per clienti, fatture, dipendenti, contratti e fornitori; amministrazione utenti separata. |
| [02 — Regole di dominio](./02-regole-dominio.md) | Regole core implementate | Archiviazione clienti, ciclo fatture e pagamenti; allegati e import/export ancora mancanti. |
| [03 — Contratti API e test](./03-api-test.md) | Parziale | Otto test Maven passano; documentazione completa e copertura di import/export e allegati da aggiungere. |
| [04 — Sicurezza](./04-sicurezza.md) | Implementata per ambiente locale | Sessioni, CSRF, BCrypt, ruoli e permessi; non equivale a una certificazione per dati reali. |
| [05 — Frontend](./05-frontend.md) | Core implementato | Pagine pubbliche, autenticazione, area ERP e CRUD; import/export/allegati non collegati. |
| [06 — Database e rilascio](./06-database-rilascio.md) | Locale soltanto | Hibernate `update`; migrazioni, backup e rilascio restano fuori scope. |

## Stato tecnico

- Backend Maven/Spring Boot in `gestionale/`; database MariaDB gestito da Compose.
- Frontend React/Vite con React Router; il servizio Docker `frontend` compila il bundle con Node e lo serve con Nginx, che inoltra `/api` al backend.
- Nginx serve il bundle statico e applica il fallback SPA richiesto da BrowserRouter.
- Gli account pubblici restano in attesa di approvazione. L'admin iniziale è configurabile solo tramite variabili d'ambiente.
- Test backend: `cd gestionale && ./mvnw test` (8 test passati nella verifica locale).
- Build e lint frontend: `cd frontend && npm run build` e `cd frontend && npm run lint` (superati).
- Smoke test locale: `/api/auth/csrf` risponde da Vite e Nginx; le route React e il fallback SPA rispondono correttamente.
- CSV/XLSX con mappatura e metadati, allegati persistenti e backup/reimport JSON+ZIP non sono ancora implementati.

Per l'ambiente locale consulta [Docker](./00-docker.md); per il perimetro approvato consulta il [piano generale](../../PLAN.md).
