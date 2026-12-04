# Lezione 03 — Service e controller

## Service

`ClienteService`, `FatturaService` e `UserService` sono componenti `@Service` creati da Spring. I repository sono ricevuti nel costruttore (dependency injection), non costruiti manualmente.

Le letture sono dichiarate `readOnly`; i metodi di scrittura usano `@Transactional`. Un service è il posto adatto per regole che coordinano più operazioni o repository.

Nel metodo `FatturaService.create` il backend:

1. azzera l'ID ricevuto dal client;
2. verifica la presenza dell'ID del cliente;
3. recupera il cliente dal repository;
4. salva la fattura collegata all'entity persistita.

## Controller

I controller sono annotati `@RestController`. `@RequestMapping` dichiara il prefisso della risorsa; `@GetMapping`, `@PostMapping`, `@PutMapping` e `@DeleteMapping` associano un verbo HTTP al metodo Java. `@PathVariable`, `@RequestParam` e `@RequestBody` estraggono rispettivamente parti dell'URL, query string e JSON.

Il controller deve restare un livello HTTP sottile: delega al service e sceglie la risposta `ResponseEntity`, senza eseguire query direttamente.

## Traccia di una richiesta

Per `GET /api/clienti/1`:

1. Spring trova `ClienteController.ottieniCliente`.
2. `@PathVariable` converte `1` in `Long`.
3. Il controller chiama `ClienteService.findById`.
4. Il service usa `ClienteRepository.findById`.
5. Se l'ID non esiste, il service lancia `ResponseStatusException` con `404 Not Found`.
6. Se esiste, Spring converte il risultato JSON.

## Esercizio

Confronta `ClienteController` e `FatturaController`: quali parti sono uguali? Quali controlli specifici alla fattura devono invece rimanere nel suo service?
