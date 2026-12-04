# Lezione 02 — Entity e repository

## Entity JPA

Un'entity annotata `@Entity` è mappata a una tabella. `@Id` marca la chiave primaria e `@GeneratedValue` delega la generazione dell'ID al database.

Le entity attuali sono:

- `Cliente`, tabella `clienti`, con ragione sociale, dati fiscali e recapiti;
- `Fattura`, tabella `fatture`, con numero, date, importi e stato;
- `User`, tabella `users`, con identificativo pubblico, nome, email e password.

`Fattura` usa `BigDecimal` per gli importi e `LocalDate` per le date. La relazione `ManyToOne` indica che più fatture possono appartenere allo stesso cliente; `Cliente` ha la relazione inversa `OneToMany`.

## Repository Spring Data

`ClienteRepository`, `FatturaRepository` e `UserRepository` estendono `JpaRepository<Entità, TipoID>`. Spring fornisce operazioni comuni come:

- `findById(id)` per recuperare un record;
- `findAll(pageable)` per recuperare una pagina;
- `save(entity)` per creare o aggiornare;
- `existsById(id)` e `deleteById(id)` per controllare e cancellare.

La paginazione passata a `findAll(Pageable)` è applicata dal database: è più efficiente che scaricare tutte le righe e tagliare una lista in memoria.

## Esercizio di lettura

Apri `FatturaService`: identifica quale repository salva la fattura e perché il servizio recupera prima il cliente associato. Poi confronta la relazione `ManyToOne` di `Fattura` con la `OneToMany` di `Cliente`.
