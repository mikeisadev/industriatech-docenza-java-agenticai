# Lezione 05 — JSON, relazioni e sicurezza

## Relazioni e serializzazione

`Cliente` contiene una lista di fatture e ogni fattura punta al cliente. Serializzare entrambe le direzioni senza accorgimenti crea un ciclo JSON. `Cliente.fatture` è marcato per non essere incluso nella risposta; le fatture si leggono dalla risorsa `/api/fatture`.

## Password: comportamento attuale

La proprietà `User.password` è marcata `WRITE_ONLY`: può essere ricevuta nel JSON in ingresso, ma non viene serializzata nelle risposte. Questo **non** cifra e non applica hash al valore salvato.

Non usare l'endpoint utenti con password reali. Hashing, autenticazione e autorizzazione non sono implementati; la password potrebbe essere persistita in chiaro.

## Altri limiti da considerare

- Il backend non ha ancora ruoli o controlli di accesso.
- Le entity sono esposte direttamente e il client può inviare campi non ancora esclusi da DTO.
- Le regole di fatturazione e le validazioni applicative sono incomplete.
- CORS consente due origini locali sulla porta `5500`; l'origine reale del frontend va verificata.
- La cancellazione di un cliente con fatture collegate dipende dal vincolo relazionale e dalla strategia di cancellazione ancora da definire.

Questa implementazione è didattica e non va usata con dati aziendali finché le attività di sicurezza nel [piano operativo](../project/04-sicurezza.md) non sono completate.
