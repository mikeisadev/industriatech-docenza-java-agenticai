# Task 05 — Frontend

**Stato: core implementato e verificato in locale; import/export e allegati in attesa delle API.**

## Stack e instradamento

- React + Vite, React Router e Three.js.
- Per lo sviluppo diretto viene usato Vite da `frontend/`; in Compose il frontend ufficiale non è un servizio Vite.
- Il `frontend/Dockerfile` compila il bundle React con Node 24 e lo serve con Nginx sulla porta host `8081`.
- Nginx inoltra `/api/` al backend e riscrive le rotte client-side su `index.html`.

## Pagine e flussi

- Pagine pubbliche: Home, Chi siamo, Contattaci, Lavora con noi, I nostri macchinari e Contributors.
- Login e registrazione hanno rotte dedicate; la registrazione resta pending fino all'approvazione admin.
- L'area `/gestionale` è protetta lato client e ogni API resta protetta lato server.
- CRUD collegato alle API core: clienti, fatture, dipendenti, contratti e fornitori.
- L'area fatture mostra pagamenti e storico; l'emissione fiscale/SDI non è prevista.
- L'area admin permette di approvare account e assegnare permessi per risorsa/azione.
- Catalogo e contributors sono dichiarati dimostrativi; non si attribuiscono persone o partnership non verificate.

## Interfaccia e accessibilità

- Header responsive, navigazione mobile, logo SVG animato e visualizzazione 3D lazy-loaded.
- La scena Three.js ha un fallback statico e rispetta `prefers-reduced-motion`.
- Form con label, validazione nativa e messaggi di errore/successo; tabelle gestiscono assenza dati, caricamento e paginazione.
- Il modulo contatti è solo dimostrativo e dichiara che non invia né salva dati.

## Limiti aperti

- Import CSV/XLSX con anteprima, mappatura e metadati per i campi extra.
- Upload/download persistente degli allegati ai contratti.
- Export JSON+ZIP e reimport del pacchetto.

## Verifiche

```sh
cd frontend
npm run lint
npm run build
```

Lint e build frontend sono superati. Il bundle React viene compilato dal Dockerfile ufficiale e servito da Nginx su Compose. In browser sono state controllate la Home, la presenza del canvas Three.js, il menu mobile, login/registrazione e il redirect dell'area protetta; il test responsive non ha rilevato overflow orizzontale.

Le API usano percorsi relativi `/api/...`; non inserire URL di servizi o dati demo come se fossero dati reali.
