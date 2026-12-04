import { lazy, Suspense, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'

const WorkflowScene = lazy(() => import('../components/WorkflowScene.jsx'))

const areas = [
  {
    number: '01',
    title: 'Clienti',
    description: 'Anagrafiche, riferimenti e contatti in un unico punto, con possibilità di archiviazione.',
    detail: 'Ragione sociale · recapiti · stato anagrafica',
  },
  {
    number: '02',
    title: 'Fatture e pagamenti',
    description: 'Documenti interni o importati, con passaggi di stato e pagamenti registrati separatamente.',
    detail: 'Bozza · emessa · pagata · storico',
  },
  {
    number: '03',
    title: 'Persone e contratti',
    description: 'Dati essenziali di dipendenti e contratti, mantenendo visibili i collegamenti tra le parti.',
    detail: 'Anagrafiche essenziali · date · stato',
  },
  {
    number: '04',
    title: 'Fornitori',
    description: 'Informazioni di contatto e riferimenti per la gestione ordinata dei rapporti di fornitura.',
    detail: 'Ragione sociale · identificativi · contatti',
  },
]

const machines = [
  {
    code: '01 / CALCOLO',
    title: 'Moduli di calcolo',
    description: 'Unità compatte per l’elaborazione e l’orchestrazione di carichi industriali.',
    kind: 'compute',
  },
  {
    code: '02 / RAFFREDDAMENTO',
    title: 'Sistemi di raffreddamento',
    description: 'Circuiti e unità di gestione termica pensati per ambienti ad alta densità.',
    kind: 'cooling',
  },
  {
    code: '03 / DISTRIBUZIONE',
    title: 'Quadri di distribuzione',
    description: 'Infrastrutture di alimentazione e monitoraggio per impianti complessi.',
    kind: 'power',
  },
]

const demoContributors = [
  { role: 'Interfaccia e accessibilità', name: 'Team Frontend' },
  { role: 'Modello dati e servizi', name: 'Team Backend' },
  { role: 'Esperienza e verifica', name: 'Design & QA' },
]

function PageIntro({ label, title, description }) {
  return (
    <header className="page-intro">
      <span className="eyebrow">{label}</span>
      <h1>{title}</h1>
      {description && <p>{description}</p>}
    </header>
  )
}

function MachineIllustration({ kind }) {
  return (
    <div aria-hidden="true" className={`machine-illustration machine-illustration--${kind}`}>
      <div className="machine-illustration__frame">
        <span className="machine-illustration__bar" />
        <span className="machine-illustration__bar" />
        <span className="machine-illustration__bar" />
        <span className="machine-illustration__light" />
      </div>
      <span className="machine-illustration__base" />
    </div>
  )
}

export function HomePage() {
  return (
    <>
      <section className="hero">
        <div className="hero__copy">
          <span className="eyebrow"><span className="eyebrow__dot" /> Gestionale per processi industriali</span>
          <h1>Il lavoro complesso.<br /><em>Più leggibile.</em></h1>
          <p>
            Industriatech riunisce i processi amministrativi che accompagnano
            persone, fornitori, clienti e infrastrutture.
          </p>
          <div className="hero__actions">
            <a className="button button--lime" href="#aree">
              Scopri le aree <span aria-hidden="true">↘</span>
            </a>
            <Link className="button button--outline" to="/login">
              Login / Registrati
            </Link>
          </div>
          <div className="hero__footnote">
            <span className="hero__marker" aria-hidden="true">01</span>
            <span>Uno spazio di lavoro progettato per tenere insieme le informazioni.</span>
          </div>
        </div>
        <div className="hero__visual">
          <div className="visual-caption">
            <span>FLUSSI CONNESSI</span>
            <span>01 — 03</span>
          </div>
          <Suspense fallback={<div aria-hidden="true" className="workflow-scene workflow-scene--loading" />}>
            <WorkflowScene />
          </Suspense>
          <div className="flow-labels">
            <span>Raccolta</span>
            <span>Coordinamento</span>
            <span>Continuità</span>
          </div>
          <span className="visual-note">Visualizzazione concettuale</span>
        </div>
      </section>

      <section className="intro-band">
        <p>Un quadro ordinato per attività che attraversano più persone e più momenti.</p>
        <div className="intro-band__index">
          <span>CLIENTI</span><i /><span>OPERAZIONI</span><i /><span>FORNITORI</span>
        </div>
      </section>

      <section className="areas-section section-pad" id="aree">
        <div className="section-heading">
          <div>
            <span className="eyebrow">Le aree del gestionale</span>
            <h2>Una vista chiara.<br /><em>Relazioni che restano visibili.</em></h2>
          </div>
          <p>Le informazioni operative sono raccolte per area, con collegamenti tra anagrafiche, documenti e responsabilità.</p>
        </div>
        <div className="area-list">
          {areas.map((area) => (
            <article className="area-row" key={area.number}>
              <span className="area-row__number">{area.number}</span>
              <h3>{area.title}</h3>
              <p>{area.description}</p>
              <span className="area-row__detail">{area.detail}</span>
            </article>
          ))}
        </div>
        <div className="areas-section__note">
          <span className="note-mark" aria-hidden="true">i</span>
          <p>Le fatture sono gestite come documenti interni o importati. Non è prevista l’emissione tramite SDI.</p>
        </div>
      </section>

      <section className="equipment-preview section-pad">
        <div className="section-heading section-heading--equipment">
          <div>
            <span className="eyebrow">Catalogo illustrativo</span>
            <h2>Macchinari e sistemi<br /><em>che fanno infrastruttura.</em></h2>
          </div>
          <Link className="text-link" to="/macchinari">Esplora la galleria <span aria-hidden="true">↗</span></Link>
        </div>
        <div className="equipment-grid">
          {machines.map((machine) => (
            <article className="equipment-card" key={machine.code}>
              <MachineIllustration kind={machine.kind} />
              <div className="equipment-card__body">
                <span className="eyebrow">{machine.code}</span>
                <h3>{machine.title}</h3>
                <p>{machine.description}</p>
              </div>
            </article>
          ))}
        </div>
        <p className="demo-disclaimer">Elementi concettuali a scopo dimostrativo: non rappresentano modelli, marchi o partnership commerciali.</p>
      </section>

      <section className="closing-band">
        <div>
          <span className="eyebrow">Industriatech</span>
          <h2>Informazioni connesse.<br /><em>Decisioni più consapevoli.</em></h2>
        </div>
        <Link className="button button--lime" to="/registrati">Richiedi l’accesso <span aria-hidden="true">↗</span></Link>
      </section>
    </>
  )
}

export function AboutPage() {
  return (
    <div className="content-page">
      <PageIntro
        label="Chi siamo"
        title={<>Processi complessi,<br /><em>senza perdere il filo.</em></>}
        description="Industriatech è un gestionale in sviluppo, pensato per raccogliere in modo ordinato le relazioni operative di un’impresa industriale."
      />
      <section className="about-grid">
        <div className="about-grid__lead">
          <span className="eyebrow">Il progetto</span>
          <p>Clienti, fornitori, persone, contratti e documenti amministrativi spesso vivono in luoghi separati. Il progetto nasce per rendere leggibili i legami tra queste informazioni.</p>
        </div>
        <div className="about-grid__items">
          <article><span>01</span><h2>Relazioni prima dei silos</h2><p>Le informazioni sono utili quando si capisce a cosa si riferiscono e con quali attività sono collegate.</p></article>
          <article><span>02</span><h2>Accesso responsabile</h2><p>Le aree riservate sono separate dalla parte pubblica e prevedono permessi assegnati dagli amministratori.</p></article>
          <article><span>03</span><h2>Perimetro esplicito</h2><p>Le funzioni si concentrano sulla gestione interna. Non sostituiscono sistemi fiscali o piattaforme esterne.</p></article>
        </div>
      </section>
      <section className="about-note">
        <span className="eyebrow">Stato del progetto</span>
        <p>La piattaforma è in fase di sviluppo. Le schermate pubbliche e gli elementi di catalogo contrassegnati come dimostrativi non descrivono clienti, risultati o disponibilità reali.</p>
      </section>
    </div>
  )
}

export function ContactPage() {
  const location = useLocation()
  const [submitted, setSubmitted] = useState(false)
  const [topic, setTopic] = useState(location.state?.topic ?? 'Informazioni sul progetto')

  function handleSubmit(event) {
    event.preventDefault()
    setSubmitted(true)
  }

  return (
    <div className="content-page contact-page">
      <PageIntro
        label="Contattaci"
        title={<>Mettiamoci<br /><em>in contatto.</em></>}
        description="Hai una domanda sul progetto o vuoi approfondire il gestionale? Usa il modulo dimostrativo qui sotto."
      />
      <div className="contact-layout">
        <div className="contact-aside">
          <span className="eyebrow">Un messaggio alla volta</span>
          <p>Al momento questo modulo non invia email né salva dati su un server. È presente per mostrare il flusso di contatto dell’interfaccia.</p>
          <div className="contact-aside__line"><span>01</span><span>Seleziona un argomento</span></div>
          <div className="contact-aside__line"><span>02</span><span>Descrivi la richiesta</span></div>
        </div>
        <form className="form-panel" onSubmit={handleSubmit}>
          <label>
            Nome
            <input autoComplete="name" name="name" placeholder="Il tuo nome" required />
          </label>
          <label>
            Email
            <input autoComplete="email" name="email" placeholder="nome@azienda.it" required type="email" />
          </label>
          <label>
            Argomento
            <select onChange={(event) => setTopic(event.target.value)} value={topic}>
              {!['Informazioni sul progetto', 'Accesso al gestionale', 'Collaborazione'].includes(topic) && (
                <option value={topic}>{topic}</option>
              )}
              <option>Informazioni sul progetto</option>
              <option>Accesso al gestionale</option>
              <option>Collaborazione</option>
            </select>
          </label>
          <label>
            Messaggio
            <textarea name="message" placeholder="Come possiamo aiutarti?" required rows="5" />
          </label>
          {submitted ? (
            <p aria-live="polite" className="form-message form-message--info">
              Modulo dimostrativo completato. Nessun dato è stato inviato o salvato.
            </p>
          ) : (
            <button className="button button--dark" type="submit">Verifica il modulo <span aria-hidden="true">↗</span></button>
          )}
        </form>
      </div>
    </div>
  )
}

export function CareersPage() {
  const roles = [
    { title: 'Operations specialist', area: 'Processi e operations' },
    { title: 'Product designer', area: 'Esperienza di prodotto' },
    { title: 'Software engineer', area: 'Sviluppo piattaforma' },
  ]

  return (
    <div className="content-page">
      <PageIntro
        label="Lavora con noi"
        title={<>Costruire bene<br /><em>richiede prospettive diverse.</em></>}
        description="Ci interessano persone attente ai processi, alla chiarezza e ai dettagli che rendono affidabile un prodotto."
      />
      <div className="careers-banner">
        <p>Le posizioni sotto sono esempi dimostrativi, non annunci di lavoro attivi.</p>
        <span aria-hidden="true">↘</span>
      </div>
      <div className="role-list">
        {roles.map((role, index) => (
          <article className="role-row" key={role.title}>
            <span className="role-row__number">0{index + 1}</span>
            <div><h2>{role.title}</h2><span>{role.area}</span></div>
            <Link aria-label={`Esprimi interesse per ${role.title}`} state={{ topic: `Collaborazione — ${role.title}` }} to="/contattaci">
              Esprimi interesse <span aria-hidden="true">↗</span>
            </Link>
          </article>
        ))}
      </div>
    </div>
  )
}

export function MachineryPage() {
  return (
    <div className="content-page machinery-page">
      <PageIntro
        label="I nostri macchinari"
        title={<>Sistemi industriali<br /><em>in una vista d’insieme.</em></>}
        description="Una galleria illustrativa di famiglie di apparecchiature che compongono infrastrutture industriali e ambienti di calcolo."
      />
      <div className="machinery-grid">
        {machines.map((machine) => (
          <article className="machinery-card" key={machine.code}>
            <MachineIllustration kind={machine.kind} />
            <div className="machinery-card__content">
              <span className="eyebrow">{machine.code}</span>
              <h2>{machine.title}</h2>
              <p>{machine.description}</p>
              <span className="machinery-card__tag">Illustrazione concettuale</span>
            </div>
          </article>
        ))}
      </div>
      <p className="demo-disclaimer">Immagini e descrizioni sono elementi dimostrativi, non schede tecniche né indicazioni di fornitura. Non sono implicate partnership con produttori.</p>
    </div>
  )
}

export function ContributorsPage() {
  return (
    <div className="content-page contributors-page">
      <PageIntro
        label="Contributors"
        title={<>Il lavoro prende forma<br /><em>insieme.</em></>}
        description="Una vista delle competenze coinvolte nel progetto. I riferimenti qui presenti sono etichette dimostrative, non nominativi di persone."
      />
      <div className="contributor-list">
        {demoContributors.map((contributor, index) => (
          <article className="contributor-row" key={contributor.role}>
            <span className="contributor-row__number">0{index + 1}</span>
            <span className="contributor-row__name">{contributor.name}</span>
            <span className="contributor-row__role">{contributor.role}</span>
          </article>
        ))}
      </div>
      <p className="demo-disclaimer">I nominativi reali potranno essere aggiunti dopo una verifica delle contribuzioni e con il consenso delle persone coinvolte.</p>
    </div>
  )
}
