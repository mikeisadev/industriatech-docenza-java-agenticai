# Lezione: Docker per Industriatech

Questa lezione spiega come Docker avvia insieme MariaDB, il backend Spring Boot e il frontend React ufficiale presente in `frontend/`. È scritta come guida didattica e usa il Dockerfile React come fonte di configurazione.

Il piano tecnico da seguire per l'implementazione è in [`docs/project/00-docker.md`](../project/00-docker.md). Prima di applicare le istruzioni operative, completare le decisioni richieste in `PLAN.md` e ottenere l'approvazione dello step Docker.

## 1. Che problema risolve Docker?

Un'applicazione come Industriatech non è un solo programma. Per funzionare ha bisogno di più parti:

- **MariaDB** conserva i dati;
- **Spring Boot** riceve le richieste e applica le regole;
- **Nginx** invia al browser i file HTML, CSS e JavaScript;
- il browser mostra la pagina e può chiedere dati al backend.

Senza una configurazione condivisa, ogni sviluppatore dovrebbe installare e configurare ogni servizio a mano. Potrebbe avere una versione diversa di Java o MariaDB e ottenere risultati diversi dagli altri.

Docker permette di descrivere l'ambiente in file e avviare servizi isolati in modo ripetibile. L'obiettivo non è "mettere tutto in un contenitore", ma dare a ciascun servizio l'ambiente di cui ha bisogno e farli comunicare in modo chiaro.

## 2. Parole fondamentali

### Immagine e container

Un'**immagine** è il modello da cui si crea un container: contiene il programma e ciò che serve per eseguirlo. Un **container** è un'istanza in esecuzione di quell'immagine.

Un esempio: l'immagine MariaDB è come una ricetta; un container MariaDB è il servizio avviato seguendo quella ricetta. Dalla stessa immagine si possono creare più container, ciascuno isolato dagli altri.

### Dockerfile

Un `Dockerfile` contiene le istruzioni per costruire un'immagine, per esempio:

- quale immagine di base usare;
- quali file copiare;
- quale comando eseguire all'avvio.

Il Dockerfile del backend costruirà il programma Java. Quello del frontend userà Nginx e copierà i file statici. MariaDB può invece essere avviato direttamente da un'immagine ufficiale, senza scrivere un Dockerfile personalizzato.

### Docker Compose

Docker Compose legge un file `docker-compose.yml` e coordina più servizi: li costruisce, li avvia, li collega in rete e assegna eventuali porte. Per questo progetto il file descriverà MariaDB, backend e frontend statico.

Compose non rende automaticamente sicura un'applicazione e non è un sistema di backup: segreti, dati persistenti e accessi vanno comunque gestiti correttamente.

## 3. I tre servizi e il percorso di una richiesta

La configurazione proposta è:

```text
Browser
  │ http://localhost:8081
  ▼
Nginx (frontend React compilato)
  ├── asset HTML/CSS/JavaScript della build Vite
  └── /api/... ──► Spring Boot (backend:8080)
                         │
                         ▼
                    MariaDB (mariadb:3306)
                         │
                         ▼
                    volume persistente
```

In pratica:

1. Il browser apre `http://localhost:8081`. `8081` è la porta del computer; Nginx ascolta sulla porta `80` all'interno del proprio container.
2. Nginx restituisce la build React generata da Vite durante la fase Node del Dockerfile.
3. Quando JavaScript richiede `/api/clienti`, Nginx inoltra la richiesta al servizio `backend`, sulla porta `8080`.
4. Spring Boot usa il driver JDBC MariaDB per leggere o scrivere i dati sul servizio `mariadb`, porta `3306`.

### Perché `mariadb` e non `localhost`?

Dentro un container, `localhost` significa "questo stesso container". Quindi, se il backend cerca `localhost:3306`, sta cercando MariaDB dentro il container backend e non la trova.

Compose crea una rete privata e assegna ai servizi nomi DNS. Il backend deve usare il nome del servizio database, per esempio `mariadb:3306`. Dal computer host, invece, `localhost` indica il computer stesso. Questi due punti di vista non vanno confusi.

### Porte: computer e container

Una mappatura come:

```yaml
ports:
  - "8081:80"
```

si legge **porta host 8081 → porta container 80**. Il browser usa la porta host. I servizi Compose si parlano usando le porte interne e i nomi dei servizi.

Non è necessario pubblicare tutte le porte. Per esempio, MariaDB dovrebbe restare raggiungibile solo dalla rete interna, a meno che uno sviluppatore non debba collegarsi con uno strumento DB sul proprio computer.

## 4. Il frontend React ufficiale

La cartella `frontend/` contiene il progetto React/Vite ufficiale. Il Dockerfile usa una fase `build` con Node 24 per eseguire `npm ci` e `npm run build`; una seconda fase Nginx copia il contenuto di `dist/` e serve il bundle compilato.

Il browser usa percorsi API relativi, per esempio `/api/clienti`. Perciò una richiesta dalla pagina `localhost:8081` arriva a Nginx sulla stessa origine e viene inoltrata al servizio backend:

Esempio didattico della regola Nginx:

```nginx
location /api/ {
    proxy_pass http://backend:8080;
}
```

Il proxy passa la richiesta al backend conservando il percorso, per esempio `/api/clienti`. Nginx usa `try_files` per restituire `index.html` alle route client-side gestite da React Router.

## 5. MariaDB, credenziali e volume

### Credenziali

Compose può leggere le variabili da un file locale `.env`. Per esempio, i nomi delle variabili saranno `MARIADB_DATABASE`, `MARIADB_USER`, `MARIADB_PASSWORD` e `MARIADB_ROOT_PASSWORD`.

- `.env.example` è un modello da distribuire, con segnaposto non segreti.
- `.env` contiene i valori usati sul proprio computer e deve essere escluso dal controllo versione.
- Il backend usa l'utente applicativo, non l'utente `root`.
- Non salvare password reali nel repository o dentro l'immagine Docker.

Le variabili `${NOME:?messaggio}` in Compose indicano che una variabile è obbligatoria. Se manca, Compose deve fermarsi con un errore chiaro invece di avviare il database con una password vuota o inventata.

### Volume: dove restano i dati?

Un container può essere ricreato o eliminato. Se i dati del database fossero conservati solo nel suo filesystem temporaneo, si rischierebbe di perderli insieme al container.

Un **volume nominato** conserva i file del database separatamente dal ciclo di vita del container. Nella configurazione proposta, `mariadb_data` viene collegato alla directory dati di MariaDB. Così `docker compose down` ferma e rimuove i container ma lascia i dati nel volume.

Un volume non è però un backup. Per proteggere dati importanti servono dump o altre procedure di backup e bisogna provare anche il ripristino.

> **Attenzione:** `docker compose down -v` rimuove anche i volumi del progetto e cancella i dati locali del database. Non usarlo come comando di arresto normale.

## 6. Come si avvia il backend Java

### JDK e JRE

Per compilare Java serve il **JDK**, che include strumenti come il compilatore. Per eseguire un JAR serve il **runtime Java** (JRE o un'immagine runtime equivalente). Perciò il Dockerfile del backend può usare due fasi:

1. una fase di build con Maven e JDK 25 che esegue `./mvnw -B package`;
2. una fase runtime più piccola che copia il JAR e lo avvia con `java -jar`.

Questo schema si chiama **multi-stage build**. Il container finale non deve contenere sorgenti, cache Maven e compilatore se non gli servono per eseguire il programma.

Usare una versione Java compatibile con quella configurata nel progetto. Al momento il `pom.xml` indica Java 25; la versione delle immagini Docker va quindi scelta di conseguenza e confermata prima dell'implementazione.

### L'utente del processo

Il backend non dovrebbe girare come `root` dentro il container. Un utente con privilegi ridotti limita i danni possibili se il processo o una configurazione vengono compromessi. È una buona pratica di esecuzione, ma non sostituisce autenticazione, autorizzazioni o aggiornamenti delle immagini.

### File ignorati nella build

Un `.dockerignore` esclude dalla build file che non servono, come `target/`, `.git/` e `.env`. Riduce il contesto inviato al motore Docker e impedisce di copiare per errore segreti o output locali nell'immagine.

## 7. Configurazione Spring e connessione al database

Oggi `application.properties` usa una connessione locale con host `localhost`, utente `root`, password vuota e `ddl-auto=update`. È una configurazione provvisoria: il backend containerizzato deve ricevere URL e credenziali dall'ambiente.

Spring Boot permette di leggere proprietà da variabili d'ambiente. Per esempio:

```properties
spring.datasource.url=${SPRING_DATASOURCE_URL}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD}
```

Compose fornisce tali valori al container backend. La URL usa il nome del servizio database:

```text
jdbc:mariadb://mariadb:3306/<nome-database>
```

La parola `mariadb` qui è il DNS interno di Compose, non un indirizzo valido necessariamente dal browser o dal computer host.

### Che cosa fa `ddl-auto`?

`spring.jpa.hibernate.ddl-auto` stabilisce come Hibernate gestisce la struttura delle tabelle:

- `update` tenta di adattare lo schema alle entity; può essere comodo per esperimenti locali, ma non è una migrazione versionata e controllabile;
- `validate` verifica che lo schema esistente sia compatibile, senza modificarlo;
- `create` e `create-drop` possono creare o eliminare tabelle e non sono impostazioni da usare con dati da conservare.

Quando il progetto adotterà uno strumento di migrazione come Flyway o Liquibase, le modifiche allo schema dovranno essere registrate e applicate in modo esplicito. La scelta dello strumento resta da approvare nel piano.

## 8. Dipendenze Spring Boot: cosa cambia e cosa no

Docker è un sistema di esecuzione e distribuzione dei processi: **non richiede una dipendenza Java speciale** per far parlare Spring Boot con MariaDB. Il driver JDBC MariaDB è già nel `pom.xml`.

Nel progetto attuale:

| Dipendenza | A cosa serve |
|---|---|
| `spring-boot-starter-webmvc` | Gestire le richieste HTTP e le API |
| `spring-boot-starter-data-jpa` | Usare JPA/Hibernate per l'accesso ai dati |
| `mariadb-java-client` | Collegarsi al server MariaDB |
| `spring-boot-starter-validation` | Validare i dati ricevuti |
| `spring-boot-starter-actuator` | Esporre informazioni operative, per esempio lo stato dell'app |
| starter `*-test` | Fornire strumenti di test |
| `spring-boot-devtools` | Facilitare lo sviluppo locale; non è una necessità del runtime Docker |

Il parent Maven Spring Boot gestisce le versioni compatibili degli starter. La base attuale usa Spring Boot 4.2.0 e gli starter modulari `spring-boot-starter-webmvc` e `spring-boot-starter-webmvc-test`. Se si cambia major version di Spring Boot, si devono controllare i nomi degli starter nella documentazione della versione scelta e aggiornare in modo coerente parent e dipendenze. Non copiare nomi da un progetto con una versione diversa senza verificarli.

Actuator può essere utile per controllare lo stato del backend, ma non significa che tutti i suoi endpoint vadano esposti. Pubblicare solo quelli necessari. I test che avviano il contesto Spring possono richiedere un database: fornire un database di test isolato o una configurazione di test adatta, senza nascondere il problema saltando i test.

## 9. Health check e ordine di avvio

MariaDB può impiegare alcuni secondi prima di accettare connessioni. Se Spring Boot parte subito, può fallire perché il database non è ancora pronto.

Un **health check** interroga periodicamente un servizio per sapere se è pronto. Compose può attendere che MariaDB risulti `healthy` prima di avviare il backend:

```yaml
depends_on:
  mariadb:
    condition: service_healthy
```

La semplice dichiarazione `depends_on: - mariadb` definisce l'ordine di avvio, ma non sempre garantisce che il database sia pronto a ricevere connessioni. Inoltre, l'applicazione dovrebbe gestire in modo chiaro eventuali errori di connessione. Per il backend si può usare l'endpoint Actuator di health se è stato configurato e reso accessibile nel modo previsto.

## 10. Cosa contiene, a grandi linee, Compose?

Un Compose file collega le scelte viste finora. Questo estratto è uno schema per capire i campi, non un file già installato nel repository:

```yaml
services:
  mariadb:
    image: mariadb:<tag-fissato>
    volumes:
      - mariadb_data:/var/lib/mysql

  backend:
    build:
      context: ./gestionale
    environment:
      SPRING_DATASOURCE_URL: jdbc:mariadb://mariadb:3306/${MARIADB_DATABASE}
    depends_on:
      mariadb:
        condition: service_healthy

  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile
    ports:
      - "8081:80"

volumes:
  mariadb_data:
```

Le parti principali:

- `services` elenca i programmi da avviare;
- `image` usa un'immagine esistente, mentre `build` chiede a Docker di crearla da un Dockerfile;
- `environment` passa configurazioni al processo nel container;
- `volumes` collega dati persistenti;
- `depends_on` descrive una dipendenza di avvio;
- `ports` pubblica una porta del container sul computer host.

Usare tag di versione fissati per le immagini, invece di `latest`: così una build futura non cambia comportamento senza che il progetto se ne accorga.

## 11. Comandi utili (dopo l'approvazione dell'implementazione)

Questi comandi sono riferimenti didattici; non sono stati eseguiti durante la scrittura di questa lezione.

```bash
# Controlla che il file Compose e le variabili siano leggibili
docker compose config

# Costruisce le immagini e avvia i servizi
docker compose up --build

# Elenca stato e porte dei servizi
docker compose ps

# Mostra i log dei servizi
docker compose logs -f

# Ferma e rimuove i container, conservando i volumi
docker compose down
```

Se un servizio non parte, leggere i log del servizio interessato prima di riprovare:

```bash
docker compose logs backend
docker compose logs mariadb
```

## 12. Problemi comuni e come ragionare

| Sintomo | Possibile causa | Controllo iniziale |
|---|---|---|
| Backend non trova MariaDB | URL con `localhost` invece del nome Compose | Verificare che la URL usi `mariadb:3306` |
| Connessione rifiutata all'avvio | MariaDB non è ancora pronta | Controllare health check e log del database |
| Accesso a `localhost:8081` fallisce | Container frontend non è avviato o la porta host è occupata | Controllare `docker compose ps` e la porta configurata |
| Browser carica la pagina ma la richiesta API fallisce | Il frontend usa ancora un URL assoluto errato oppure il proxy non è configurato | Ispezionare la richiesta nella scheda Network del browser e i log Nginx/backend |
| I dati esistono ancora dopo `down` | Il volume nominato conserva correttamente i dati | È il comportamento previsto |
| Le credenziali cambiate non funzionano su un volume già usato | Le variabili inizializzano il database vuoto e non modificano account esistenti | Verificare il volume e gestire la rotazione come operazione separata |
| La build del backend fallisce nei test | Un test può richiedere MariaDB o una configurazione specifica | Leggere l'errore e predisporre un database/configurazione di test |

Evitare di cancellare volumi come primo tentativo di diagnosi: si possono perdere dati. Prima capire l'errore e verificare quali dati sono conservati.

## 13. Riepilogo

- Immagine = modello; container = processo avviato da quel modello.
- Compose coordina più container e offre loro una rete privata.
- `localhost` dentro un container indica quel container; per parlare a un altro servizio si usa il suo nome Compose.
- La forma `8081:80` pubblica la porta 80 del container sulla porta 8081 del computer.
- Un volume nominato mantiene i dati MariaDB anche quando il container viene ricreato; non sostituisce un backup.
- Il Dockerfile compila il frontend React con Node/Vite e Nginx serve il bundle statico; Nginx inoltra `/api/` al backend e mantiene il fallback delle route SPA.
- Le credenziali arrivano dall'ambiente e non vanno committate.
- Non serve una nuova dipendenza Spring per Docker; la versione degli starter deve restare coerente col parent Boot.

## 14. Domande di autoverifica

1. Perché il backend deve collegarsi a `mariadb:3306` invece che a `localhost:3306`?
2. Quale porta usa il browser nella mappatura `8081:80`?
3. Cosa succede ai dati se si esegue `docker compose down`? E se si aggiunge `-v`?
4. Qual è la differenza tra immagine Docker e container?
5. Perché è utile che Nginx inoltri `/api/` invece di far chiamare al browser un altro host?
6. Qual è il ruolo del driver MariaDB nel `pom.xml`? Docker lo sostituisce?
7. Perché il risultato di un health check è diverso dal semplice ordine di avvio?

## Limiti

Questa lezione e il piano tecnico descrivono un ambiente di sviluppo locale. Prima di un rilascio reale servono decisioni e verifiche specifiche per segreti, TLS, accessi, backup, aggiornamenti delle immagini, logging e disponibilità. Non usare dati aziendali reali in un ambiente locale non approvato.

## Debugging con Docker 

