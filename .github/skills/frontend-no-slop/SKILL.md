---
name: frontend-no-slop
description: "Use when designing, implementing, or reviewing frontend interfaces in this workspace. Create purposeful, coherent, accessible UI and avoid generic AI-generated patterns, placeholder content, and nonfunctional interactions."
---

# Frontend senza AI slop

Realizza interfacce specifiche per il prodotto e per le persone che le useranno. La qualità viene da scelte motivate, contenuti credibili e comportamenti completi, non dall'aggiunta automatica di effetti o componenti decorativi.

## Prima di intervenire

- Leggi il codice e gli stili dell'area interessata, i componenti riutilizzabili, gli script disponibili e i requisiti pertinenti. Mantieni le convenzioni e lo stack già presenti.
- Individua l'utente, il compito principale della schermata e l'azione che deve risultare più chiara. Usa requisiti e dati forniti; non inventare funzionalità, metriche, prezzi, testimonianze o identità visive.
- Se mancano dettagli non bloccanti, fai assunzioni minime e reversibili. Chiedi chiarimenti quando una decisione cambia sostanzialmente prodotto, flusso o direzione visiva.
- Rispetta le istruzioni specifiche del repository prima di modificare il frontend. In questo progetto, consulta `PLAN.md`: non avviare lo sviluppo React + Vite finché l'utente non ha avviato Vite da `frontend/` e non ha autorizzato esplicitamente il lavoro.

## Direzione visiva

- Scegli una gerarchia visiva e un linguaggio coerenti con il contesto, i contenuti e le priorità della schermata. Ogni scelta di tipografia, colore, spaziatura e layout deve aiutare comprensione o uso.
- Evita come soluzioni predefinite i pattern intercambiabili da template: hero sovradimensionati, gradienti ornamentali, glow, glassmorphism, ombre pesanti, pillole ovunque, griglie di card ripetute e icone decorative. Usali solo se richiesti o chiaramente funzionali al concept.
- Preferisci una composizione semplice e riconoscibile. Non aggiungere sezioni, animazioni, illustrazioni o componenti per riempire spazio; non trasformare ogni contenuto in una card.
- Usa le risorse già presenti quando sono pertinenti. Non introdurre immagini stock o asset fittizi al posto di contenuti specifici.

## Contenuti e interazioni

- Scrivi testi brevi, concreti e coerenti con lingua e tono del progetto. Niente lorem ipsum, slogan generici o testo dimostrativo presentato come reale.
- Ogni controllo deve avere uno scopo e un risultato: collega link e pulsanti alla destinazione o all'azione corretta; evita controlli finti e handler vuoti.
- Progetta gli stati pertinenti: caricamento, errore, assenza di risultati, successo, disabilitato e validazione. Non mostrare dati inventati come se provenissero dal backend.
- Usa elementi HTML semantici e nativi quando appropriato. In React, segui la sintassi e i pattern del progetto, inclusi handler `onClick` e attributi `className`.

## Responsive e accessibilità

- Verifica la schermata a larghezze mobile e desktop: layout fluidi, contenuti leggibili, nessuno scroll orizzontale involontario e controlli utilizzabili al tocco.
- Assicura struttura semantica, label associate ai campi, nomi accessibili, ordine di tab coerente, focus visibile e contrasto adeguato.
- Non comunicare significati solo con il colore. Rispetta `prefers-reduced-motion` se introduci animazioni; mantienile brevi e funzionali.

## Implementazione e verifica

- Fai la modifica più piccola che risolve il compito. Riusa componenti e dipendenze esistenti; non aggiungere librerie, astrazioni o configurazioni senza necessità concreta.
- Non sostituire l'intera interfaccia o cancellare funzionalità esistenti se la richiesta riguarda un'area circoscritta.
- Esegui i controlli pertinenti disponibili, almeno build e lint quando applicabili. Correggi gli errori causati dalla modifica e segnala eventuali verifiche non eseguibili.
- Se puoi visualizzare l'interfaccia, controlla il risultato reale, gli stati principali e le dimensioni responsive; non considerare una build riuscita come prova della qualità visiva.
- Nella risposta finale riassumi cosa è cambiato e quali verifiche sono state eseguite. Dichiara con chiarezza eventuali limiti o assunzioni.
