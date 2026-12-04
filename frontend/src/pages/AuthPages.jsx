import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/useAuth.js'
import BrandMark from '../components/BrandMark.jsx'

function AuthFrame({ children, eyebrow, title, description }) {
  return (
    <main className="auth-page">
      <section className="auth-story">
        <Link aria-label="Industriatech, home" className="auth-story__brand" to="/"><BrandMark /></Link>
        <div>
          <span className="eyebrow">{eyebrow}</span>
          <h1>{title}</h1>
          <p>{description}</p>
        </div>
        <Link className="auth-story__back" to="/">← Torna al sito</Link>
      </section>
      <section className="auth-form-wrap">
        {children}
      </section>
    </main>
  )
}

export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [values, setValues] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      await login(values)
      const requestedPath = location.state?.from?.pathname
      navigate(requestedPath?.startsWith('/gestionale') ? requestedPath : '/gestionale', { replace: true })
    } catch (requestError) {
      setError(requestError.status === 401 || requestError.status === 403
        ? 'Credenziali non valide o account in attesa di approvazione.'
        : requestError.message || 'Accesso non riuscito. Riprova.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <AuthFrame
      description="Accedi all’area gestionale per consultare le informazioni autorizzate."
      eyebrow="Area riservata"
      title={<>Bentornato<br /><em>in Industriatech.</em></>}
    >
      <div className="auth-form-heading">
        <span className="eyebrow">Accedi</span>
        <h2>Entra nel tuo spazio</h2>
        <p>Usa l’indirizzo email associato al tuo account.</p>
      </div>
      <form className="form-panel form-panel--auth" onSubmit={handleSubmit}>
        <label>
          Email
          <input
            autoComplete="email"
            autoFocus
            onChange={(event) => setValues({ ...values, email: event.target.value })}
            required
            type="email"
            value={values.email}
          />
        </label>
        <label>
          Password
          <input
            autoComplete="current-password"
            onChange={(event) => setValues({ ...values, password: event.target.value })}
            required
            type="password"
            value={values.password}
          />
        </label>
        {error && <p aria-live="polite" className="form-message form-message--error">{error}</p>}
        <button className="button button--dark button--full" disabled={submitting} type="submit">
          {submitting ? 'Accesso in corso…' : 'Accedi'} <span aria-hidden="true">↗</span>
        </button>
      </form>
      <p className="auth-switch">Non hai un account? <Link to="/registrati">Richiedi l’accesso</Link></p>
    </AuthFrame>
  )
}

export function RegisterPage() {
  const { register } = useAuth()
  const [values, setValues] = useState({
    firstname: '',
    lastname: '',
    email: '',
    password: '',
    confirmation: '',
  })
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSuccess('')
    if (values.password !== values.confirmation) {
      setError('Le password non coincidono.')
      return
    }
    setSubmitting(true)
    try {
      const response = await register({
        firstname: values.firstname,
        lastname: values.lastname,
        email: values.email,
        password: values.password,
      })
      setSuccess(response.message)
      setValues({ firstname: '', lastname: '', email: '', password: '', confirmation: '' })
    } catch (requestError) {
      setError(requestError.message || 'Registrazione non riuscita. Riprova.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <AuthFrame
      description="Crea una richiesta di accesso per l’area gestionale. L’attivazione richiede l’approvazione di un amministratore."
      eyebrow="Accesso al gestionale"
      title={<>Un accesso<br /><em>da richiedere.</em></>}
    >
      <div className="auth-form-heading">
        <span className="eyebrow">Registrazione</span>
        <h2>Richiedi un account</h2>
        <p>La richiesta viene inviata all’amministratore per l’approvazione.</p>
      </div>
      <form className="form-panel form-panel--auth" onSubmit={handleSubmit}>
        <div className="form-grid">
          <label>
            Nome
            <input autoComplete="given-name" onChange={(event) => setValues({ ...values, firstname: event.target.value })} required value={values.firstname} />
          </label>
          <label>
            Cognome
            <input autoComplete="family-name" onChange={(event) => setValues({ ...values, lastname: event.target.value })} required value={values.lastname} />
          </label>
        </div>
        <label>
          Email
          <input autoComplete="email" onChange={(event) => setValues({ ...values, email: event.target.value })} required type="email" value={values.email} />
        </label>
        <label>
          Password
          <input autoComplete="new-password" maxLength="72" minLength="12" onChange={(event) => setValues({ ...values, password: event.target.value })} required type="password" value={values.password} />
          <span className="field-hint">Almeno 12 caratteri.</span>
        </label>
        <label>
          Conferma password
          <input autoComplete="new-password" maxLength="72" onChange={(event) => setValues({ ...values, confirmation: event.target.value })} required type="password" value={values.confirmation} />
        </label>
        {error && <p aria-live="polite" className="form-message form-message--error">{error}</p>}
        {success && <p aria-live="polite" className="form-message form-message--success">{success}</p>}
        {!success && (
          <button className="button button--dark button--full" disabled={submitting} type="submit">
            {submitting ? 'Invio richiesta…' : 'Invia richiesta'} <span aria-hidden="true">↗</span>
          </button>
        )}
      </form>
      <p className="auth-switch">Hai già un account? <Link to="/login">Accedi</Link></p>
    </AuthFrame>
  )
}
