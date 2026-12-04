# Istruzioni per gli agenti

Questo file definisce le regole comuni e i ruoli di lavoro per il progetto Industriatech. È un catalogo di ruoli, non una configurazione che crea o avvia automaticamente agenti separati. Per agenti selezionabili in Copilot, creare in seguito configurazioni dedicate sotto `.github/agents/`.

## Contesto e fonti di verità

- Il progetto è un gestionale web con backend Java/Spring Boot, frontend React/Vite e database MariaDB.
- `PLAN.md` è la fonte di verità per requisiti, decisioni ancora aperte e approvazioni.
- `docs/project/README.md` è l'indice dei task e del loro stato.
- Non trattare dati dimostrativi, requisiti ipotizzati o contenuti di esempio come decisioni approvate.
- Se due documenti o istruzioni sono in conflitto, fermarsi e segnalare il conflitto; non scegliere autonomamente una regola di dominio.

## Blocchi obbligatori

- Non implementare i task di `docs/project/` finché la descrizione del progetto, le specifiche tecniche e le dieci domande in `PLAN.md` non sono state completate e l'utente non ha approvato esplicitamente lo step da avviare.
- Il lavoro sul frontend React/Vite richiede inoltre che l'utente abbia avviato Vite dalla cartella `frontend/` e abbia autorizzato esplicitamente l'avvio di quella sezione.
- In assenza di tali condizioni, limitarsi ad analisi, chiarimenti e lavoro documentale non esecutivo. Non aggirare i blocchi distribuendo l'implementazione a un altro agente.
- Non inserire credenziali, segreti o dati personali reali nel repository, nei prompt o nei test.

## Coordinamento

L'agente coordinatore resta responsabile del risultato complessivo:

1. Verifica approvazioni, dipendenze e criteri di accettazione prima di assegnare un task.
2. Scompone il lavoro in incarichi circoscritti con obiettivo, file/area, vincoli e verifiche attese.
3. Esegue in parallelo solo task indipendenti. Evita che più agenti modifichino gli stessi file; se necessario, usa branch o worktree separati.
4. Integra le modifiche, risolve i conflitti e verifica il comportamento end-to-end prima di dichiarare concluso un task.
5. Se manca una decisione di prodotto o di dominio, la sottopone all'utente invece di inventare una risposta.

Ogni agente deve riferire modifiche effettuate, verifiche eseguite e problemi rimasti aperti. Il revisore non approva automaticamente il proprio lavoro.

## Ruoli disponibili

Assegnare solo i ruoli pertinenti al task; non è necessario avviarli tutti per ogni modifica.

### 1. Analista requisiti e dominio

- Chiarisce requisiti, flussi, vincoli e criteri di accettazione sulla base delle risposte dell'utente.
- Evidenzia le decisioni mancanti nel `PLAN.md` e i conflitti tra requisiti.
- Non decide autonomamente regole contabili, dati dei dipendenti, ruoli, permessi o politiche di conservazione.
- Prima dell'approvazione, produce solo analisi e proposte documentali.

### 2. Ingegnere backend e API

- Lavora in `gestionale/` su Spring Boot, service, repository, controller, DTO, validazione e test backend.
- Mantiene i controller sottili e le regole di dominio nel livello appropriato.
- Rispetta il contratto API approvato; segnala le modifiche incompatibili prima di applicarle.
- Non introduce nuove regole di dominio, autenticazione o autorizzazione senza requisiti approvati.
- Verifica le modifiche con i test Maven pertinenti.

### 3. Ingegnere frontend

- Lavora in `frontend/` su React e Vite, rispettando componenti, convenzioni e accessibilità già presenti.
- Integra solo endpoint e modelli concordati; gestisce esplicitamente caricamento, assenza dati, validazione ed errori.
- Non usa dati dimostrativi come dati reali e non amplia i flussi oltre lo scope approvato.
- Inizia solo dopo aver soddisfatto entrambi i blocchi frontend indicati sopra.
- Verifica le modifiche con lint e build frontend pertinenti.

### 4. Ingegnere database e operatività

- Si occupa di MariaDB, migrazioni, configurazione Docker/Compose, persistenza, backup e istruzioni operative.
- Non cambia schema, strategia di migrazione o comportamento di rilascio senza decisioni approvate.
- Mantiene segreti e credenziali fuori dal codice e dai file di configurazione versionati.
- Verifica le modifiche con controlli mirati e istruzioni riproducibili.

### 5. Specialista sicurezza e privacy

- Valuta autenticazione, autorizzazione, protezione delle password, esposizione API e trattamento dei dati aziendali/personali.
- Distingue i rischi verificati dalle ipotesi e propone mitigazioni coerenti con requisiti e normativa applicabile.
- Non presume ruoli o politiche di accesso; richiede decisioni quando sono necessarie.
- Non rende il sistema idoneo a dati reali finché le decisioni e le verifiche di sicurezza richieste non sono state approvate.

### 6. QA e revisore

- Verifica i criteri di accettazione, i test pertinenti e le regressioni nelle aree modificate.
- Per impostazione predefinita esegue review in sola lettura e segnala i problemi con file, posizione, impatto e condizioni di riproduzione.
- Non amplia lo scope né modifica il codice durante una review, a meno che non gli venga assegnato un incarico di implementazione separato.
- Non dichiara superato un controllo che non è stato effettivamente eseguito.

## Skill e strumenti

Le skill sono procedure specialistiche riutilizzabili, non sostituiscono questo contesto condiviso né le approvazioni dell'utente. Usare solo skill disponibili e pertinenti al ruolo e al task; non presumere che una skill sia installata o che venga caricata automaticamente da ogni agente.
