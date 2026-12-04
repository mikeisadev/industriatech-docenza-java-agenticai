# Lezione 06 — Test ed esercizi

## Test presenti

Il test `ApplicationTests` verifica che il contesto Spring si avvii. Non copre ancora le regole CRUD, i codici HTTP o gli effetti sul database.

Per eseguirlo:

```bash
cd gestionale
./mvnw test
```

Per il frontend:

```bash
cd frontend
npm run build
```

## Esercizi

1. Segui una richiesta `GET /api/clienti/1` da controller a repository.
2. Chiama un ID inesistente e verifica lo stato HTTP.
3. Prova `GET /api/clienti?dimensione=101` e verifica `400 Bad Request`.
4. Crea una fattura indicando un ID cliente inesistente.
5. Proponi un test service per il caso in cui la fattura non contiene il cliente.
6. Individua quali test impedirebbero che una password venga salvata o restituita in chiaro.

## Passo successivo

Consulta l'indice del [piano operativo](../project/README.md) per distinguere i task già completati da quelli ancora da fare. Per avvio e persistenza Docker, consulta la [lezione Docker](./00-docker.md).
