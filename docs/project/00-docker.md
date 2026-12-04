# Docker Compose locale

## Servizi

| Servizio | Funzione | Porta host |
|---|---|---:|
| `mariadb` | Database MariaDB con volume persistente `mariadb_data` | Interna a Compose |
| `backend` | API Spring Boot, collegata a MariaDB | `8080` |
| `frontend` | Frontend React ufficiale: build Vite in Node 24 e servizio statico Nginx | `8081` |
| `phpmyadmin` | Strumento locale per amministrare MariaDB | `8082` |

Il frontend React ufficiale viene compilato dal `frontend/Dockerfile`, copiato in Nginx e servito sulla porta 80 del container. Nginx usa il fallback SPA per React Router e inoltra `/api/` al servizio `backend`.
Compose attende che il backend superi il controllo di salute su `/actuator/health` prima di avviare il frontend; Nginx risolve nuovamente il nome `backend` periodicamente per gestire la ricreazione del container.

## Credenziali e avvio

1. Copiare `.env.example` in `.env` e valorizzare localmente i campi MariaDB. Il file `.env` è ignorato da Git e non va condiviso.
2. Per abilitare l'amministrazione iniziale, valorizzare `INDUSTRIATECH_BOOTSTRAP_ADMIN_EMAIL` e `INDUSTRIATECH_BOOTSTRAP_ADMIN_PASSWORD` con credenziali locali robuste. L'admin viene creato al primo avvio del backend; la password non viene stampata nei log.
3. Eseguire `docker compose config -q` per validare la configurazione.
4. Eseguire `docker compose up --build` e attendere che MariaDB sia healthy e il backend abbia completato l'avvio.
5. Aprire `http://localhost:8081` per il frontend React ufficiale.

La password di bootstrap deve essere fornita soltanto nell'ambiente locale. Non usare dati aziendali reali: questa configurazione è destinata allo sviluppo.

## API e test

- Dalla stessa origine del frontend, l'API è disponibile sotto `/api`.
- L'accesso diretto locale al backend è `http://localhost:8080`.
- Per lo sviluppo diretto da `frontend/`, Vite usa `API_PROXY_TARGET` se impostata oppure `http://localhost:8080` come target predefinito.
- Verifica eseguita: immagini `backend` e `frontend` ricostruite; backend healthy prima dell'avvio frontend; `/`, `/login` e `/api/auth/csrf` rispondono `200` da Nginx (`8081`).
- Verifica eseguita: le route statiche `/chi-siamo`, `/login`, `/registrati` e `/gestionale/clienti` restituiscono l'app SPA tramite Nginx.
- Per rimuovere i container senza cancellare i dati: `docker compose down`.
- `docker compose down -v` elimina anche il volume MariaDB: non eseguirlo se vuoi conservare il database.
- Test backend: `cd gestionale && ./mvnw test`.

## Limiti operativi

Hibernate usa `ddl-auto=update` solo per lo sviluppo locale. Non sono configurati migrazioni versionate, backup verificati, ripristino o rilascio di produzione. PHPMyAdmin e le porte pubblicate sono strumenti locali e non devono essere esposti su reti pubbliche.
