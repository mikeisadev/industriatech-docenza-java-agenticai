# Three.js per scene industriali

Usa queste indicazioni quando crei, modifichi o verifichi scene Three.js in React.

## Contesto del progetto

- Il frontend usa React e Vite; Three.js è una dipendenza del progetto. Verifica le API contro la versione installata prima di usare esempi o metodi di memoria.
- Mantieni le scene illustrative, leggere e coerenti con i contenuti industriali approvati. Non presentare modelli generici come macchinari reali o prodotti di un produttore.
- Preferisci geometrie essenziali, pochi materiali e una gerarchia visiva leggibile a effetti decorativi o shader non necessari.

## Integrazione React

- Crea renderer, scena e camera in un effetto associato a un elemento `ref`; non costruirli durante il render.
- Dimensiona il renderer sul contenitore con `ResizeObserver`, aggiorna aspect ratio e matrice di proiezione della camera e limita il pixel ratio per contenere il costo GPU.
- Anima solo ciò che comunica un flusso o una relazione. Rispetta `prefers-reduced-motion` mostrando una composizione statica.
- Alla pulizia dell'effetto scollega observer ed eventi, annulla il frame pendente, rilascia geometrie/materiali e chiama `renderer.dispose()`.
- Prevedi un fallback leggibile se WebGL non è disponibile. La scena decorativa non deve nascondere etichette o informazioni necessarie; usa markup HTML accessibile per queste ultime.

## Verifica

- Controlla desktop e mobile, resize, modalità reduced-motion e assenza di errori console.
- Verifica che il ciclo di animazione venga fermato allo smontaggio e che la scena non crei renderer duplicati durante il remount di React Strict Mode.
- Mantieni la scena lazy-loaded quando non è necessaria all'avvio, così il bundle principale non carica Three.js per tutte le rotte.

## Fonte

Questa guida è stata redatta per il progetto a partire dai temi di fondamentali, geometria e performance del repository [CloudAI-X/threejs-skills](https://github.com/CloudAI-X/threejs-skills), distribuito con licenza MIT. Gli esempi upstream indicano Three.js r186; il progetto deve invece verificare le API rispetto alla propria dipendenza installata.
