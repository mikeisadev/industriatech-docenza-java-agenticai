# Task 02 — Regole di dominio

**Stato: regole core implementate.** Le decisioni approvate sono descritte in [PLAN.md](../../PLAN.md).

## Cliente

- Ragione sociale obbligatoria; tipo `PRIVATO` o `AZIENDA`.
- Partita IVA, codice fiscale ed email sono facoltativi e univoci se valorizzati.
- La cancellazione è un'archiviazione; le fatture collegate restano presenti.

## Fattura e pagamenti

- Si registrano documenti interni o già emessi/importati. Non c'è emissione fiscale né invio SDI.
- Numero, importi e date vengono conservati come ricevuti; il backend non calcola aliquote.
- La creazione assegna `BOZZA`; da bozza si può passare a `EMESSA`.
- Un pagamento richiede una fattura emessa, importo positivo e non superiore al saldo residuo.
- La fattura diventa `PAGATA` quando la somma dei pagamenti raggiunge il totale.
- Si può annullare una fattura in bozza o emessa solo se non ha pagamenti. Pagamenti e cambi di stato sono registrati separatamente.
- `SCADUTA` è ancora presente nell'enum ma non viene assegnato automaticamente: notifiche e processi di scadenza sono esclusi da questa fase.

## Dipendenti, contratti e fornitori

- Le entity core sono presenti; gli editor vedono di default solo nome e cognome dei dipendenti.
- I contratti possono essere di lavoro o di fornitura e mantengono lo storico degli stati.
- Il campo stato del contratto è una stringa: non sono state introdotte transizioni specifiche non definite dall'utente.
- Il collegamento opzionale contratto-fattura è presente; il caricamento persistente degli allegati è ancora da implementare.

## Test

`cd gestionale && ./mvnw -Dtest=InvoiceLifecycleTests test` verifica il ciclo di vita della fattura e i pagamenti.
