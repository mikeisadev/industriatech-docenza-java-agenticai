# Task 06 — Database e rilascio

**Stato: configurazione per sviluppo locale; produzione fuori scope.**

## Database locale

- MariaDB 11.8.5 è il servizio database in Docker Compose.
- La connessione Spring usa `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD`.
- I dati sono persistiti nel volume Compose `mariadb_data`.
- Hibernate usa `ddl-auto=update` per lo sviluppo; Flyway e Liquibase non sono configurati.
- Non eseguire `docker compose down -v` se vuoi conservare il database locale.

## Limiti

Non sono stati definiti né verificati migrazioni versionate, backup, ripristino, retention, alta disponibilità o rilascio in produzione. Le porte e gli strumenti di amministrazione Compose sono solo per uso locale. Non usare dati aziendali reali in questo ambiente.

Prima di un ambiente condiviso occorre definire e approvare strategia migrazioni, procedure di backup/ripristino, gestione dei segreti, TLS, esposizione rete e conservazione dei dati.
