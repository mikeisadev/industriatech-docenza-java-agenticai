# Lezione 04 — API REST e richieste curl

## Risorse disponibili

| Risorsa | Percorso | Operazioni |
|---|---|---|
| Clienti | `/api/clienti` | `GET` lista, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| Fatture | `/api/fatture` | `GET` lista, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| Utenti | `/api/users` | `GET` lista, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |

Le liste accettano `pagina` da zero e `dimensione` tra 1 e 100; i valori predefiniti sono rispettivamente 0 e 20. La risposta è un array JSON.

## Codici HTTP usati

- `200 OK`: lettura o aggiornamento riusciti.
- `201 Created`: creazione riuscita; la risposta include `Location`.
- `204 No Content`: cancellazione riuscita.
- `400 Bad Request`: parametri di paginazione non validi o fattura senza un cliente valido.
- `404 Not Found`: risorsa o cliente associato inesistente.

## Esempi

Elencare clienti:

```bash
curl "http://localhost:8080/api/clienti?pagina=0&dimensione=20"
```

Creare un cliente:

```bash
curl -X POST "http://localhost:8080/api/clienti" \
  -H "Content-Type: application/json" \
  -d '{
    "ragioneSociale": "Esempio S.r.l.",
    "partitaIva": "12345678901",
    "email": "info@example.test",
    "citta": "Milano",
    "provincia": "MI"
  }'
```

Creare una fattura per il cliente con ID 1:

```bash
curl -X POST "http://localhost:8080/api/fatture" \
  -H "Content-Type: application/json" \
  -d '{
    "numero": "FT-2026-001",
    "dataEmissione": "2026-12-01",
    "dataScadenza": "2026-12-31",
    "imponibile": 100.00,
    "iva": 22.00,
    "totale": 122.00,
    "stato": "BOZZA",
    "cliente": { "id": 1 }
  }'
```

Le date usano `AAAA-MM-GG`; lo stato deve essere uno dei valori dell'enumerazione `StatoFattura`.

## Nota sul contratto

I controller attuali ricevono e restituiscono entity JPA. DTO e validazione completa sono attività future; la struttura dei JSON potrebbe quindi cambiare.
