# Industriatech — piano di progetto

> **Stato: approvato per l'esecuzione dell'intero piano.** Le risposte dell'utente e le decisioni confermate durante la sessione aggiornano il perimetro qui sotto. Il rilascio resta limitato all'ambiente Docker locale; non sono autorizzati dati aziendali reali o uso in produzione.

## 1. Riepilogo

- **Nome:** Industriatech
- **Tipologia:** gestionale interno aziendale
- **Scopo dichiarato:** gestire fatture, clienti, contratti di lavoro e dipendenti.
- **Backend:** Java + Spring Boot
- **Frontend:** React + Vite
- **Database:** MariaDB
- **Docker:** sì, Docker Compose per sviluppo locale
- **Lingua iniziale:** italiano
- **Utenti e ruoli:** admin ed editor; le registrazioni pubbliche restano pending fino all'approvazione admin

L'applicazione è una web app: il frontend React comunica via HTTP/JSON con API REST Spring Boot; il backend applica regole e validazioni e accede a MariaDB tramite Spring Data JPA. Docker Compose è l'ambiente locale concordato; il rilascio in produzione non è in scope.

## 2. Stato della base esistente e allineamento

Questa sezione fotografa l'implementazione dopo l'approvazione del piano; non certifica la prontezza per dati reali o produzione.

| Area | Esistente | Allineamento al piano / lavoro da chiarire |
|---|---|---|
| Backend | Progetto Maven con Spring Boot 4.2.0, Java 25, Spring Security, JPA, validazione e driver MariaDB. | Autenticazione a sessione e API core implementate; import/export, allegati e verifiche end-to-end restano da completare. |
| Modello dati | Entity per clienti, fatture, dipendenti, contratti, fornitori, utenti, permessi, pagamenti e storico stato. | Metadati d'importazione e persistenza degli allegati non sono ancora implementati. |
| Repository | Repository Spring Data JPA per le entità gestionali. | Le liste core sono paginate; filtri e reportistica non sono inclusi nella prima versione. |
| Service layer | Service CRUD e regole core per account, permessi, archiviazione clienti, fatture, pagamenti e storico. | Import/export e gestione allegati restano da implementare. |
| API/controller | API JSON per autenticazione, amministrazione utenti e risorse gestionali. | DTO e validazione sono presenti nelle API core; documentazione API e test completi restano da allineare. |
| Configurazione database | MariaDB usa variabili `SPRING_DATASOURCE_*`; Hibernate usa `ddl-auto=update`. | Solo per sviluppo locale; migrazioni versionate e ripristino operativo non sono in scope. |
| Frontend | React/Vite con React Router, pagine pubbliche, autenticazione, ERP protetto e CRUD core. | Import/export, metadati e allegati non sono ancora collegati; build e smoke test UI/API locali verificati. |
| Docker | Compose include MariaDB, backend e frontend React compilato con Nginx. | Build delle immagini e avvio locale da verificare dopo il collegamento ufficiale. |
| Test | Otto test Maven passano; lint e build frontend superati. | Copertura di import/export e allegati non presente; smoke test delle route, dei proxy e del fallback SPA eseguiti. |

### Cosa non è ancora implementato

Non risultano ancora implementati: import CSV/XLSX con mappatura e persistenza dei campi extra, allegati ai contratti, esportazione JSON+ZIP e reimport del pacchetto. Il database resta configurato per lo sviluppo con aggiornamento Hibernate; migrazioni e rilascio di produzione sono fuori scope.

## 3. Descrizione del progetto

- **Azienda e contesto d'uso:** IndustriaTech è un ERP web per un'attività nel settore high-tech e datacenter. Le pagine pubbliche descrivono azienda e prodotto; l'ERP è disponibile nell'area riservata dopo il login. Il catalogo pubblico usa solo dati dimostrativi e non dichiara partnership reali.
- **Problema concreto:** gestire in un unico strumento clienti, fatture interne/importate, dipendenti, contratti e fornitori, mantenendo le relazioni e i documenti associati.
- **Utenti:** l'admin gestisce tutte le aree, crea o approva utenze e assegna permessi. L'editor riceve permessi espliciti dall'admin; per i dipendenti il privilegio minimo mostra solo nome e cognome.
- **Risultato atteso:** flussi CRUD verificabili per le entità approvate, importazione CSV/XLSX con mappatura delle colonne e metadati per i campi non mappati, esportazione JSON con allegati in ZIP e possibilità di ricostruire i dati esportati.
- **Processi e integrazioni:** non sono previste integrazioni con software esterni nella prima versione. CSV/XLSX sono le fonti d'importazione previste; gli strumenti/processi attuali da sostituire non sono stati specificati.
- **Vincoli:** interfaccia web utilizzabile anche da browser mobile; esecuzione locale tramite Docker Compose; contesto Italia. Le fatture sono registrazioni interne o importazioni, non emissione fiscale né invio allo SDI. Le nuove registrazioni restano in attesa di approvazione admin. Non usare dati personali o credenziali reali.
- **Esclusioni iniziali:** invio SDI, integrazioni con software esterni, notifiche email/in-app e collegamenti IoT/MQTT (previsti eventualmente in futuro). Backup e rilascio in produzione non fanno parte di questa fase.

## 4. Specifiche tecniche — da completare prima dell'avvio

Le tecnologie principali sono state indicate. I dettagli non forniti restano decisioni aperte e non vanno considerati già approvati.

### 4.1 Tecnologie e struttura

- Java 25 e Spring Boot 4.2.0, come definiti dal Dockerfile e dal `gestionale/pom.xml`.
- Backend: Maven Wrapper.
- Frontend: Node 24 (immagine `node:24-alpine`), React 19.3.1 e Vite 8.4.0; React Router sarà usato per le rotte.
- Frontend statico: Nginx 1.29.4-alpine.
- Database: MariaDB 11.8.5, tag fissato in Compose (non `latest`).
- Docker Compose è l'ambiente concordato per sviluppo e verifica locale; produzione non è in scope.
- Convenzioni: mantenere quelle già presenti nei rispettivi moduli e i contratti REST JSON.

### 4.2 Database

- MariaDB: 11.8.5 (tag attuale in Compose).
- Nome database: variabile `MARIADB_DATABASE`; credenziali solo tramite variabili d'ambiente.
- Ambiente: Docker Compose locale.
- Connessione/credenziali: variabili d'ambiente o secret manager; non inserire credenziali reali nel repository.
- Strategia migrazioni: Flyway non verrà introdotto in questa fase; mantenere l'aggiornamento Hibernate esistente solo per lo sviluppo locale.
- Backup/ripristino e rilascio in produzione sono fuori scope per questa fase.
- Configurazione esistente: `ddl-auto=update`; non considerarla idonea per produzione.

### 4.3 Entity e regole di dominio

Compilare o confermare i campi, i vincoli, le relazioni e il ciclo di vita per ciascuna entità.

| Entità proposta | Stato | Specifiche approvate / limiti attuali |
|---|---|---|
| Cliente | Implementata con anagrafica, recapiti e relazione fatture. | Ragione sociale obbligatoria; partita IVA, codice fiscale ed email univoci quando presenti; tipo privato/azienda. La cancellazione archivia e non elimina fatture collegate. |
| Fattura | Implementata con numero, date, importi, cliente, pagamenti e storico stato. | Registrazione interna/importazione, senza emissione fiscale o SDI. Conservare importi forniti senza calcolare aliquote. Stati bozza → emessa → pagata; annullamento prima del pagamento. |
| Dipendente | Implementata con identificativo pubblico, nome e cognome, collegabile ai contratti. | Limitare i dati personali al minimo approvato. Visibilità editor minima limitata a nome/cognome salvo permesso esplicito. |
| Contratto | Implementata per tipologie lavoro/fornitura, date, stato, collegamenti a dipendente/fornitore/fattura e storico. | Gli allegati persistenti restano da completare; gli stati restano stringhe, senza ulteriori regole di dominio non approvate. |
| Fornitore | Implementata con identificativo pubblico, ragione sociale, identificativi fiscali e recapiti. | Dati limitati alle necessità del rapporto e dei contratti/fatture. |
| Utente/permessi | Implementata con sessioni, BCrypt, ruoli e permessi persistiti. | Registrazioni pubbliche pending; admin bootstrap da variabili d'ambiente, creazione/approvazione account e assegnazione permessi. Default deny salvo la visibilità minima approvata dei dipendenti. |

L'implementazione non sostituisce le verifiche di sicurezza e privacy richieste prima dell'uso con dati reali.

### 4.4 Repository

Sono presenti repository Spring Data JPA per le entità gestionali. Le liste core usano la paginazione lato database; non sono definiti filtri o report aggiuntivi.

### 4.5 Service layer

I service CRUD e le regole core approvate sono implementati; mantenere le regole nei service e completare i test e i flussi mancanti di import/export e allegati.

### 4.6 Controller e API

- Stile: API REST JSON.
- Risorse: clienti, fatture, dipendenti, contratti, fornitori, utenti e permessi.
- Per ogni risorsa, specificare operazioni, campi di richiesta/risposta, filtri, paginazione e codici di errore.
- Proteggere l'area ERP con Spring Security; account pubblici in stato pending fino all'approvazione admin. Non abilitare emissione o trasmissione fiscale delle fatture.
- Autenticazione/autorizzazione a sessione e CSRF sono configurati; CORS è limitato alle origini locali previste.
- Endpoint core: `/api/auth`, `/api/admin/users`, `/api/clienti`, `/api/fatture`, `/api/dipendenti`, `/api/contratti`, `/api/fornitori`. Le liste gestionali applicano paginazione.

### 4.7 Frontend

- React + Vite, interfaccia web responsive.
- Il frontend React ufficiale viene compilato dal `frontend/Dockerfile` e servito da Nginx nel servizio `frontend`; Vite resta disponibile per lo sviluppo locale.
- Pagine pubbliche: Home, Chi siamo, Contattaci, Lavora con noi, I nostri macchinari e Contributors; accesso e registrazione hanno rotte dedicate.
- React Router gestisce le pagine pubbliche, login/registrazione e le rotte dell'area ERP protetta. Le schermate di accesso non concedono accesso prima dell'approvazione.
- Catalogo e contenuti senza fonti reali devono essere chiaramente marcati come dimostrativi; non attribuire partnership reali. Non inventare nomi di contributors reali.
- Gestire stati di caricamento, errore, assenza dati, validazione e successo; UI responsive e accessibile, rispettando `prefers-reduced-motion`.

### 4.8 Docker e operatività

- Docker Compose locale con MariaDB 11.8.5, backend e frontend React ufficiale compilato e servito da Nginx con fallback SPA; PHPMyAdmin è uno strumento locale.
- Mantenere le credenziali in variabili d'ambiente; non inserire segreti o dati personali reali.
- Backup e rilascio condiviso/produzione non sono in scope e non vanno dichiarati verificati.

## 5. Dieci domande progettuali e di prodotto — rispondere prima di iniziare

1. **Utenti e accessi:** chi userà il gestionale (ruoli e numero di utenti) e quali operazioni potrà eseguire ciascun ruolo? 

**Risposta:** admin e editor sono i ruoli gestiti da questo ERP. L'admin gestirà tutto l'ERP, può creare utenze e avrà i massimi privilegi. L'editor avrà i permessi garantiti durante la creazione dell'utenza. 

2. **Priorità del prodotto:** qual è il problema più urgente e quali sono le tre funzioni indispensabili per la prima versione?

**Risposta:** le funzionalità più importanti sono la parte di gestione di Clienti, Fatture, Dipendenti e Contratti con le relazioni tra tutte le entità.

3. **Clienti:** quali dati del cliente sono necessari, come si cerca un cliente e si può archiviare o eliminare un'anagrafica?

**Risposta:** i dati necessari per un cliente sono: ragione sociale, partita iva, codice fiscale (unico), email (unico). Il resto dei campi sono facoltativi. Io metterei anche un campo "Tipo di cliente" con possibilità di decidere se è un privato o con azienda.

4. **Fatture:** il sistema deve solo registrare fatture già emesse o anche crearle/emetterle? Quali regole servono per numeri, IVA, scadenze, pagamenti, annullamenti e documenti?

**Risposta:** le fatture sono registrazioni interne o fatture già emesse importate. Non si emettono documenti fiscali né si inviano allo SDI. Si conservano numero, importi e date forniti; i pagamenti sono registrazioni separate, con transizioni di stato e annullamento prima del pagamento.

5. **Dipendenti:** quali informazioni anagrafiche e lavorative devono essere gestite, chi può vederle e quali dati devono restare riservati?

**Risposta:** tutte le informazioni delle entity devono essere visibili dall'admin. L'editor può vedere soltanto nome e cognome, salvo permessi capillari di visualizzazione concesse dall'admin.

6. **Contratti:** quali tipologie, stati e date vanno gestiti? Serve conservare lo storico e allegare documenti?

**Risposta:** serve conservare lo storico e allegare documenti. I contratti sono di lavoro oppure di fornitura per l'acquisto di macchinari; devono potersi collegare a dipendente/fornitore e alla fattura pertinente. Gli stati riguardano il pagamento della fattura del contratto di fornitura o il processo del contratto di lavoro. Le date di creazione e dei cambi di stato vanno conservate.

7. **Flussi e approvazioni:** chi inserisce, controlla o approva fatture e contratti? Ci sono notifiche, promemoria o scadenze importanti?

**Risposta:** L'admin gestisce tutto e può applicare permessi specifici verso l'editor. Le notifiche riguardano le scadenze di pagamenti o scadenze di contratti di lavoro. In futuro implementeremo le notifiche via email o quelle in-app tramite stream di eventi.

8. **Ricerca e report:** quali filtri, esportazioni o report sono necessari (per periodo, cliente, stato, dipendente o altri criteri)?

**Risposta:** devo poter esportare tutti i dati in JSON con relativi dati caricati in uno zip. Chiaramente i file caricati devono essere salvati con UUID e legati al JSON così posso reimportare tutto, lo zip può essere spacchettato e il re-upload dei file segue la logica di ricostruzione originaria.

9. **Integrazioni e dati iniziali:** esistono software, file CSV/Excel o servizi con cui integrare il gestionale o da cui importare dati?

**Risposta:** per ora non devo integrare nessuno software. Ma puoi crearmi un importatore smart che mappa le colonne del file CSV/Excel appena caricato e vado a collegarle alle colonne previste dalla entity, il resto dei dati finisce in una tabella meta-data per ogni entity.

10. **Operatività e rilascio:** dove verrà eseguito il software, da quali dispositivi/reti sarà accessibile e quali requisiti di backup, disponibilità e conservazione dei dati sono necessari?

**Risposta**: per ora il software rimane web. Sarà accessibile anche da dispositivi mobile tramite browser. In futuro voglio aggiungere un aggancio a dispositivi IOT tramite rete LAN/WAN e in futuro MQTT. 

## 6. Criteri generali di completamento

- Le specifiche tecniche e la descrizione del progetto sono state completate e le dieci domande hanno ricevuto risposta.
- Ogni funzione approvata ha criteri di accettazione comprensibili e verificabili.
- Regole e validazioni sono testate; API e frontend gestiscono in modo esplicito errori e casi senza dati.
- Il frontend React comunica con le API approvate; i dati persistono in MariaDB.
- I servizi e le istruzioni Docker concordati consentono un avvio ripetibile, senza credenziali inserite nel codice.
- Nessun dato dimostrativo è scambiato per dato reale dell'azienda.

## 7. Procedura di approvazione

1. La descrizione e le specifiche sopra riportate riflettono le decisioni comunicate dall'utente; gli elementi esplicitamente esclusi restano fuori scope.
2. Le dieci domande della sezione 5 hanno ricevuto risposta.
3. L'utente ha approvato l'intero piano, inclusi backend, Spring Security e frontend React/Vite con React Router.
