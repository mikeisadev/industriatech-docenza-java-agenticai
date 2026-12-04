# Frontend IndustriaTech

Il frontend ufficiale e React 19 con Vite, React Router e Three.js.

## Sviluppo

```sh
npm run dev
```

Vite usa `/api` come percorso relativo e può inoltrare le richieste al backend
tramite `API_PROXY_TARGET` oppure al target locale predefinito
`http://localhost:8080`.

## Build Docker ufficiale

Il servizio `frontend` usa `Dockerfile`: Node 24 esegue la build Vite, poi
Nginx serve il bundle sulla porta 8081. Nginx gestisce il fallback React Router
e inoltra `/api/` al servizio backend.
