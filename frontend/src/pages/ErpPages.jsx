import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, NavLink, Outlet, useNavigate, useParams } from 'react-router-dom'
import { apiRequest } from '../api.js'
import { useAuth } from '../context/useAuth.js'
import BrandMark from '../components/BrandMark.jsx'

const resourceActions = ['READ', 'CREATE', 'UPDATE', 'DELETE']
const TODAY = new Date().toISOString().slice(0, 10)
const resources = [
  ['CLIENTE', 'Clienti'],
  ['FATTURA', 'Fatture'],
  ['DIPENDENTE', 'Dipendenti'],
  ['CONTRATTO', 'Contratti'],
  ['FORNITORE', 'Fornitori'],
]

const entityDefinitions = {
  clienti: {
    title: 'Clienti',
    resource: 'CLIENTE',
    endpoint: '/clienti',
    columns: [
      { key: 'id', label: 'ID' },
      { key: 'ragioneSociale', label: 'Ragione sociale' },
      { key: 'tipoCliente', label: 'Tipo' },
      { key: 'email', label: 'Email' },
      { key: 'archiviato', label: 'Stato' },
    ],
    fields: [
      { key: 'ragioneSociale', label: 'Ragione sociale', required: true },
      { key: 'tipoCliente', label: 'Tipo cliente', type: 'select', options: ['AZIENDA', 'PRIVATO'], required: true },
      { key: 'partitaIva', label: 'Partita IVA', required: false },
      { key: 'codiceFiscale', label: 'Codice fiscale', required: false },
      { key: 'email', label: 'Email', type: 'email', required: false },
      { key: 'telefono', label: 'Telefono', required: false },
      { key: 'indirizzo', label: 'Indirizzo', required: false },
      { key: 'citta', label: 'Città', required: false },
      { key: 'cap', label: 'CAP', required: false },
      { key: 'provincia', label: 'Provincia', required: false },
    ],
  },
  fatture: {
    title: 'Fatture',
    resource: 'FATTURA',
    endpoint: '/fatture',
    columns: [
      { key: 'numero', label: 'Numero' },
      { key: 'dataEmissione', label: 'Data emissione' },
      { key: 'totale', label: 'Totale' },
      { key: 'stato', label: 'Stato' },
      { key: 'clienteId', label: 'ID cliente' },
    ],
    fields: [
      { key: 'numero', label: 'Numero documento', required: true },
      { key: 'dataEmissione', label: 'Data emissione', type: 'date', required: true },
      { key: 'dataScadenza', label: 'Data scadenza', type: 'date', required: false },
      { key: 'imponibile', label: 'Imponibile', type: 'number', step: '0.01', required: true },
      { key: 'iva', label: 'IVA', type: 'number', step: '0.01', required: true },
      { key: 'totale', label: 'Totale', type: 'number', step: '0.01', required: true },
      { key: 'clienteId', label: 'ID cliente', type: 'number', required: true },
      { key: 'note', label: 'Note', type: 'textarea', required: false },
    ],
  },
  dipendenti: {
    title: 'Dipendenti',
    resource: 'DIPENDENTE',
    endpoint: '/dipendenti',
    columns: [
      { key: 'id', label: 'ID' },
      { key: 'nome', label: 'Nome' },
      { key: 'cognome', label: 'Cognome' },
    ],
    fields: [
      { key: 'nome', label: 'Nome', required: true },
      { key: 'cognome', label: 'Cognome', required: true },
    ],
  },
  fornitori: {
    title: 'Fornitori',
    resource: 'FORNITORE',
    endpoint: '/fornitori',
    columns: [
      { key: 'id', label: 'ID' },
      { key: 'ragioneSociale', label: 'Ragione sociale' },
      { key: 'partitaIva', label: 'Partita IVA' },
      { key: 'email', label: 'Email' },
      { key: 'telefono', label: 'Telefono' },
    ],
    fields: [
      { key: 'ragioneSociale', label: 'Ragione sociale', required: true },
      { key: 'partitaIva', label: 'Partita IVA', required: false },
      { key: 'codiceFiscale', label: 'Codice fiscale', required: false },
      { key: 'email', label: 'Email', type: 'email', required: false },
      { key: 'telefono', label: 'Telefono', required: false },
    ],
  },
  contratti: {
    title: 'Contratti',
    resource: 'CONTRATTO',
    endpoint: '/contratti',
    columns: [
      { key: 'tipo', label: 'Tipo' },
      { key: 'stato', label: 'Stato' },
      { key: 'dataInizio', label: 'Data inizio' },
      { key: 'dataFine', label: 'Data fine' },
      { key: 'dipendenteId', label: 'ID dipendente' },
      { key: 'fornitoreId', label: 'ID fornitore' },
      { key: 'fatturaId', label: 'ID fattura' },
    ],
    fields: [
      { key: 'tipo', label: 'Tipo contratto', type: 'select', options: ['LAVORO', 'FORNITURA'], required: true },
      { key: 'stato', label: 'Stato', required: true },
      { key: 'dataInizio', label: 'Data inizio', type: 'date', required: true },
      { key: 'dataFine', label: 'Data fine', type: 'date', required: false },
      { key: 'dipendenteId', label: 'ID dipendente (facoltativo)', type: 'number', required: false },
      { key: 'fornitoreId', label: 'ID fornitore (facoltativo)', type: 'number', required: false },
      { key: 'fatturaId', label: 'ID fattura (facoltativo)', type: 'number', required: false },
      { key: 'documentoUuid', label: 'Riferimento documento', required: false },
    ],
  },
}

function hasPermission(user, resource, action) {
  if (user?.role === 'ADMIN') return true
  if (resource === 'DIPENDENTE' && action === 'READ') return true
  return user?.permissions?.some((permission) => (
    permission.resource === resource && permission.action === action && !permission.fieldName
  )) ?? false
}

function canOpenArea(user, area) {
  return hasPermission(user, entityDefinitions[area].resource, 'READ')
}

function formatValue(value, key) {
  if (value === null || value === undefined || value === '') return '—'
  if (key === 'totale') {
    return new Intl.NumberFormat('it-IT', { style: 'currency', currency: 'EUR' }).format(Number(value))
  }
  if (typeof value === 'boolean') return value ? 'Archiviato' : 'Attivo'
  return String(value)
}

function createFormValues(definition, row) {
  return Object.fromEntries(definition.fields.map(({ key }) => [key, row?.[key] ?? '']))
}

function ErpHome() {
  const { user } = useAuth()
  const areas = Object.entries(entityDefinitions).filter(([area]) => canOpenArea(user, area))

  return (
    <section className="erp-overview">
      <span className="eyebrow">Area gestionale</span>
      <h1>Buongiorno, {user.firstname}.</h1>
      <p className="erp-overview__intro">Scegli un’area per consultare i dati a cui hai accesso.</p>
      <div className="erp-area-grid">
        {areas.map(([area, definition], index) => (
          <Link className="erp-area-card" key={area} to={`/gestionale/${area}`}>
            <span className="erp-area-card__number">0{index + 1}</span>
            <h2>{definition.title}</h2>
            <span>Apri area <span aria-hidden="true">↗</span></span>
          </Link>
        ))}
        {user.role === 'ADMIN' && (
          <Link className="erp-area-card" to="/gestionale/utenti">
            <span className="erp-area-card__number">06</span>
            <h2>Utenti</h2>
            <span>Gestisci accessi <span aria-hidden="true">↗</span></span>
          </Link>
        )}
      </div>
      {areas.length === 0 && user.role !== 'ADMIN' && (
        <p className="empty-state">Non sono ancora disponibili aree per il tuo account. Contatta un amministratore.</p>
      )}
    </section>
  )
}

function EntityForm({ definition, initialValues, onCancel, onSave, saving }) {
  const [values, setValues] = useState(initialValues)
  const [error, setError] = useState('')

  async function submit(event) {
    event.preventDefault()
    setError('')
    const body = Object.fromEntries(definition.fields.map(({ key, type }) => {
      const value = values[key]
      if (value === '') return [key, null]
      if (type === 'number') return [key, Number(value)]
      return [key, value]
    }))
    try {
      await onSave(body)
    } catch (requestError) {
      setError(requestError.message || 'Salvataggio non riuscito.')
    }
  }

  return (
    <form className="erp-form" onSubmit={submit}>
      <div className="erp-form__grid">
        {definition.fields.map((field) => (
          <label className={field.type === 'textarea' ? 'erp-form__wide' : ''} key={field.key}>
            {field.label}
            {field.type === 'select' ? (
              <select
                onChange={(event) => setValues({ ...values, [field.key]: event.target.value })}
                required={field.required}
                value={values[field.key]}
              >
                <option value="">Seleziona</option>
                {field.options.map((option) => <option key={option} value={option}>{option}</option>)}
              </select>
            ) : field.type === 'textarea' ? (
              <textarea
                onChange={(event) => setValues({ ...values, [field.key]: event.target.value })}
                required={field.required}
                rows="3"
                value={values[field.key]}
              />
            ) : (
              <input
                onChange={(event) => setValues({ ...values, [field.key]: event.target.value })}
                required={field.required}
                step={field.step}
                type={field.type ?? 'text'}
                value={values[field.key]}
              />
            )}
          </label>
        ))}
      </div>
      {error && <p aria-live="polite" className="form-message form-message--error">{error}</p>}
      <div className="erp-form__actions">
        <button className="button button--quiet" onClick={onCancel} type="button">Annulla</button>
        <button className="button button--dark" disabled={saving} type="submit">{saving ? 'Salvataggio…' : 'Salva'}</button>
      </div>
    </form>
  )
}

function InvoiceDetails({ invoice, canUpdate, onUpdated, onReload, details, loadingDetails, loadError }) {
  const payments = details?.payments ?? []
  const history = details?.history ?? []
  const [error, setError] = useState('')
  const [paymentForm, setPaymentForm] = useState({
    importo: '',
    dataPagamento: TODAY,
    note: '',
  })

  async function changeStatus(status) {
    setError('')
    try {
      await apiRequest(`/fatture/${invoice.id}/stato`, { method: 'PATCH', body: { stato: status } })
      await onUpdated()
      await onReload()
    } catch (requestError) {
      setError(requestError.message)
    }
  }

  async function registerPayment(event) {
    event.preventDefault()
    setError('')
    try {
      await apiRequest(`/fatture/${invoice.id}/pagamenti`, {
        method: 'POST',
        body: { ...paymentForm, importo: Number(paymentForm.importo) },
      })
      setPaymentForm({ ...paymentForm, importo: '', note: '' })
      await onUpdated()
      await onReload()
    } catch (requestError) {
      setError(requestError.message)
    }
  }

  return (
    <div className="invoice-detail">
      <div className="invoice-detail__columns">
        <section>
          <h3>Pagamenti</h3>
          {loadingDetails ? <p className="muted-copy">Caricamento…</p> : payments.length ? (
            <ul className="detail-list">
              {payments.map((payment) => (
                <li key={payment.id}>
                  <span>{payment.dataPagamento}</span>
                  <strong>{formatValue(payment.importo, 'totale')}</strong>
                  {payment.note && <small>{payment.note}</small>}
                </li>
              ))}
            </ul>
          ) : <p className="muted-copy">Nessun pagamento registrato.</p>}
        </section>
        <section>
          <h3>Storico</h3>
          {loadingDetails ? <p className="muted-copy">Caricamento…</p> : history.length ? (
            <ul className="detail-list">
              {history.map((item, index) => (
                <li key={`${item.stato}-${item.cambiatoIl}-${index}`}>
                  <span>{new Date(item.cambiatoIl).toLocaleString('it-IT')}</span>
                  <strong>{item.stato}</strong>
                  {item.cambiatoDa && <small>{item.cambiatoDa}</small>}
                </li>
              ))}
            </ul>
          ) : <p className="muted-copy">Nessun passaggio registrato.</p>}
        </section>
      </div>
      {canUpdate && invoice.stato === 'BOZZA' && (
        <button className="button button--quiet button--small" onClick={() => changeStatus('EMESSA')} type="button">
          Segna come emessa
        </button>
      )}
      {canUpdate && ['BOZZA', 'EMESSA'].includes(invoice.stato) && (
        <button className="button button--quiet button--small" onClick={() => changeStatus('ANNULLATA')} type="button">
          Annulla fattura
        </button>
      )}
      {canUpdate && invoice.stato === 'EMESSA' && (
        <form className="payment-form" onSubmit={registerPayment}>
          <h3>Registra un pagamento</h3>
          <label>Importo<input min="0.01" onChange={(event) => setPaymentForm({ ...paymentForm, importo: event.target.value })} required step="0.01" type="number" value={paymentForm.importo} /></label>
          <label>Data<input onChange={(event) => setPaymentForm({ ...paymentForm, dataPagamento: event.target.value })} required type="date" value={paymentForm.dataPagamento} /></label>
          <label>Note<input onChange={(event) => setPaymentForm({ ...paymentForm, note: event.target.value })} value={paymentForm.note} /></label>
          <button className="button button--dark button--small" type="submit">Registra pagamento</button>
        </form>
      )}
      {(loadError || error) && <p aria-live="polite" className="form-message form-message--error">{loadError || error}</p>}
    </div>
  )
}

function EntityManager({ area }) {
  const { user } = useAuth()
  const definition = entityDefinitions[area]
  const [rows, setRows] = useState([])
  const [page, setPage] = useState(0)
  const [hasMore, setHasMore] = useState(false)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [editor, setEditor] = useState(null)
  const [saving, setSaving] = useState(false)
  const [expandedInvoice, setExpandedInvoice] = useState(null)
  const [invoiceDetails, setInvoiceDetails] = useState({})
  const [invoiceDetailsLoading, setInvoiceDetailsLoading] = useState({})
  const [invoiceDetailsError, setInvoiceDetailsError] = useState({})

  const loadRows = useCallback(async ({ nextPage = 0, append = false } = {}) => {
    try {
      const result = await apiRequest(`${definition.endpoint}?pagina=${nextPage}&dimensione=20`)
      setRows((current) => append ? [...current, ...result] : result)
      setPage(nextPage)
      setHasMore(result.length === 20)
      setError('')
    } catch (requestError) {
      setError(requestError.message || 'Impossibile caricare i dati.')
    } finally {
      setLoading(false)
    }
  }, [definition.endpoint])

  useEffect(() => {
    let active = true
    apiRequest(`${definition.endpoint}?pagina=0&dimensione=20`)
      .then((result) => {
        if (!active) return
        setRows(result)
        setPage(0)
        setHasMore(result.length === 20)
        setError('')
      })
      .catch((requestError) => {
        if (active) setError(requestError.message || 'Impossibile caricare i dati.')
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [definition.endpoint])

  const canCreate = hasPermission(user, definition.resource, 'CREATE')
  const canUpdate = hasPermission(user, definition.resource, 'UPDATE')
  const canDelete = hasPermission(user, definition.resource, 'DELETE')

  async function saveRecord(body) {
    setSaving(true)
    try {
      await apiRequest(editor.row ? `${definition.endpoint}/${editor.row.id}` : definition.endpoint, {
        method: editor.row ? 'PUT' : 'POST',
        body,
      })
      setEditor(null)
      setNotice(editor.row ? 'Modifiche salvate.' : 'Elemento creato.')
      await loadRows()
    } finally {
      setSaving(false)
    }
  }

  async function deleteRecord(row) {
    const action = area === 'clienti' ? 'archiviare il cliente' : area === 'fatture' ? 'annullare la fattura' : 'eliminare questo elemento'
    if (!window.confirm(`Confermi di ${action}?`)) return
    setError('')
    setNotice('')
    try {
      await apiRequest(`${definition.endpoint}/${row.id}`, { method: 'DELETE' })
      setNotice(area === 'clienti' ? 'Cliente archiviato.' : area === 'fatture' ? 'Fattura annullata.' : 'Elemento eliminato.')
      await loadRows()
    } catch (requestError) {
      setError(requestError.message)
    }
  }

  async function loadInvoiceDetails(id) {
    setInvoiceDetailsLoading((current) => ({ ...current, [id]: true }))
    setInvoiceDetailsError((current) => ({ ...current, [id]: '' }))
    try {
      const [payments, history] = await Promise.all([
        apiRequest(`/fatture/${id}/pagamenti`),
        apiRequest(`/fatture/${id}/storico`),
      ])
      setInvoiceDetails((current) => ({ ...current, [id]: { payments, history } }))
    } catch (requestError) {
      setInvoiceDetailsError((current) => ({ ...current, [id]: requestError.message }))
    } finally {
      setInvoiceDetailsLoading((current) => ({ ...current, [id]: false }))
    }
  }

  async function toggleInvoiceDetails(row) {
    if (expandedInvoice === row.id) {
      setExpandedInvoice(null)
      return
    }
    setExpandedInvoice(row.id)
    await loadInvoiceDetails(row.id)
  }

  function renderCell(row, column) {
    if (column.key === 'stato') {
      return <span className={`status-tag status-tag--${String(row[column.key]).toLowerCase()}`}>{formatValue(row[column.key], column.key)}</span>
    }
    return formatValue(row[column.key], column.key)
  }

  return (
    <section className="data-page">
      <div className="data-page__heading">
        <div>
          <span className="eyebrow">Gestione dati</span>
          <h1>{definition.title}</h1>
        </div>
        {canCreate && (
          <button className="button button--dark" onClick={() => setEditor({ row: null })} type="button">
            Aggiungi elemento <span aria-hidden="true">＋</span>
          </button>
        )}
      </div>
      {notice && <p aria-live="polite" className="form-message form-message--success">{notice}</p>}
      {editor && (
        <section aria-label={editor.row ? `Modifica ${definition.title}` : `Nuovo elemento: ${definition.title}`} className="editor-panel">
          <div className="editor-panel__heading">
            <h2>{editor.row ? 'Modifica elemento' : 'Nuovo elemento'}</h2>
            <button aria-label="Chiudi modulo" className="icon-button" onClick={() => setEditor(null)} type="button">×</button>
          </div>
          <EntityForm
            definition={definition}
            initialValues={createFormValues(definition, editor.row)}
            key={editor.row?.id ?? 'new'}
            onCancel={() => setEditor(null)}
            onSave={saveRecord}
            saving={saving}
          />
        </section>
      )}
      {error && <p aria-live="polite" className="form-message form-message--error">{error}</p>}
      {loading && rows.length === 0 ? (
        <p className="empty-state">Caricamento dei dati…</p>
      ) : rows.length === 0 ? (
        <p className="empty-state">{error ? 'I dati non sono disponibili.' : 'Non ci sono elementi da mostrare.'}</p>
      ) : (
        <div className="data-table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                {definition.columns.map((column) => <th key={column.key} scope="col">{column.label}</th>)}
                {(canUpdate || canDelete || area === 'fatture') && <th scope="col">Azioni</th>}
              </tr>
            </thead>
            <tbody>
              {rows.map((row) => (
                <FragmentRow
                  area={area}
                  canDelete={canDelete}
                  canUpdate={canUpdate}
                  columns={definition.columns}
                  deleteRecord={deleteRecord}
                  key={row.id}
                  onEdit={() => setEditor({ row })}
                  onToggleInvoice={() => toggleInvoiceDetails(row)}
                  renderCell={renderCell}
                  row={row}
                  expanded={expandedInvoice === row.id}
                  refresh={() => loadRows()}
                  details={invoiceDetails[row.id]}
                  detailsLoading={invoiceDetailsLoading[row.id]}
                  detailsError={invoiceDetailsError[row.id]}
                  reloadDetails={() => loadInvoiceDetails(row.id)}
                />
              ))}
            </tbody>
          </table>
        </div>
      )}
      {hasMore && (
        <button className="button button--quiet load-more" disabled={loading} onClick={() => loadRows({ nextPage: page + 1, append: true })} type="button">
          {loading ? 'Caricamento…' : 'Carica altri'}
        </button>
      )}
    </section>
  )
}

function FragmentRow({ area, canDelete, canUpdate, columns, deleteRecord, expanded, onEdit, onToggleInvoice, refresh, renderCell, row, details, detailsLoading, detailsError, reloadDetails }) {
  return (
    <>
      <tr>
        {columns.map((column) => <td key={column.key}>{renderCell(row, column)}</td>)}
        {(canUpdate || canDelete || area === 'fatture') && (
          <td className="table-actions">
            {canUpdate && (area !== 'fatture' || row.stato === 'BOZZA') && !row.archiviato && (
              <button className="text-button" onClick={onEdit} type="button">Modifica</button>
            )}
            {canDelete && row.stato !== 'ANNULLATA' && !row.archiviato && (
              <button className="text-button text-button--danger" onClick={() => deleteRecord(row)} type="button">
                {area === 'clienti' ? 'Archivia' : area === 'fatture' ? 'Annulla' : 'Elimina'}
              </button>
            )}
            {area === 'fatture' && (
              <button className="text-button" onClick={onToggleInvoice} type="button">
                {expanded ? 'Chiudi dettagli' : 'Pagamenti e storico'}
              </button>
            )}
          </td>
        )}
      </tr>
      {expanded && area === 'fatture' && (
        <tr className="data-table__detail-row">
          <td colSpan={columns.length + 1}>
            <InvoiceDetails
              canUpdate={canUpdate}
              details={details}
              invoice={row}
              loadError={detailsError}
              loadingDetails={detailsLoading}
              onReload={reloadDetails}
              onUpdated={refresh}
            />
          </td>
        </tr>
      )}
    </>
  )
}

function UsersManager() {
  const [users, setUsers] = useState([])
  const [grants, setGrants] = useState({})
  const [loading, setLoading] = useState(true)
  const [busyId, setBusyId] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [createOpen, setCreateOpen] = useState(false)
  const [creating, setCreating] = useState(false)
  const [createError, setCreateError] = useState('')
  const [newUser, setNewUser] = useState({
    firstname: '',
    lastname: '',
    email: '',
    password: '',
    role: 'EDITOR',
  })

  const loadUsers = useCallback(async () => {
    try {
      const result = await apiRequest('/admin/users')
      setUsers(result)
      setError('')
      setGrants(Object.fromEntries(result.map((user) => [
        user.id,
        user.permissions
          .filter((permission) => permission.resource !== 'UTENTE')
          .map(({ resource, action, fieldName }) => ({ resource, action, fieldName })),
      ])))
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    let active = true
    apiRequest('/admin/users')
      .then((result) => {
        if (!active) return
        setUsers(result)
        setGrants(Object.fromEntries(result.map((user) => [
          user.id,
          user.permissions
            .filter((permission) => permission.resource !== 'UTENTE')
            .map(({ resource, action, fieldName }) => ({ resource, action, fieldName })),
        ])))
        setError('')
      })
      .catch((requestError) => {
        if (active) setError(requestError.message)
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [])

  const toggleGrant = (userId, resource, action) => {
    setGrants((current) => {
      const currentGrants = current[userId] ?? []
      const exists = currentGrants.some((grant) => grant.resource === resource && grant.action === action)
      return {
        ...current,
        [userId]: exists
          ? currentGrants.filter((grant) => grant.resource !== resource || grant.action !== action)
          : [...currentGrants, { resource, action, fieldName: null }],
      }
    })
  }

  async function saveUserAccess(user, approve = false) {
    setBusyId(user.id)
    setError('')
    setNotice('')
    try {
      const permissions = grants[user.id] ?? []
      await apiRequest(approve ? `/admin/users/${user.id}/approve` : `/admin/users/${user.id}/permissions`, {
        method: approve ? 'POST' : 'PUT',
        body: { permissions },
      })
      setNotice(approve ? `Account approvato: ${user.email}` : `Permessi aggiornati: ${user.email}`)
      await loadUsers()
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setBusyId(null)
    }
  }

  async function changeAccountStatus(user, accountStatus) {
    setBusyId(user.id)
    setError('')
    setNotice('')
    try {
      await apiRequest(`/admin/users/${user.id}/status`, {
        method: 'PATCH',
        body: { accountStatus },
      })
      setNotice(`Stato aggiornato per ${user.email}.`)
      await loadUsers()
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setBusyId(null)
    }
  }

  async function createUser(event) {
    event.preventDefault()
    setCreating(true)
    setCreateError('')
    setError('')
    try {
      await apiRequest('/admin/users', {
        method: 'POST',
        body: { ...newUser, permissions: [] },
      })
      setNotice(`Account creato per ${newUser.email}.`)
      setNewUser({ firstname: '', lastname: '', email: '', password: '', role: 'EDITOR' })
      setCreateOpen(false)
      await loadUsers()
    } catch (requestError) {
      setCreateError(requestError.message)
    } finally {
      setCreating(false)
    }
  }

  return (
    <section className="data-page">
      <div className="data-page__heading">
        <div><span className="eyebrow">Amministrazione</span><h1>Utenti e permessi</h1></div>
        <button className="button button--dark" onClick={() => setCreateOpen((open) => !open)} type="button">
          {createOpen ? 'Chiudi' : 'Crea utente'}
        </button>
      </div>
      <p className="data-page__intro">Approva le richieste e assegna i permessi minimi necessari a ciascun account.</p>
      {notice && <p aria-live="polite" className="form-message form-message--success">{notice}</p>}
      {error && <p aria-live="polite" className="form-message form-message--error">{error}</p>}
      {createOpen && (
        <form className="editor-panel" onSubmit={createUser}>
          <div className="editor-panel__heading"><h2>Crea un account</h2></div>
          <div className="erp-form__grid">
            <label>Nome<input autoComplete="given-name" onChange={(event) => setNewUser({ ...newUser, firstname: event.target.value })} required value={newUser.firstname} /></label>
            <label>Cognome<input autoComplete="family-name" onChange={(event) => setNewUser({ ...newUser, lastname: event.target.value })} required value={newUser.lastname} /></label>
            <label>Email<input autoComplete="email" onChange={(event) => setNewUser({ ...newUser, email: event.target.value })} required type="email" value={newUser.email} /></label>
            <label>Password temporanea<input autoComplete="new-password" maxLength="72" minLength="12" onChange={(event) => setNewUser({ ...newUser, password: event.target.value })} required type="password" value={newUser.password} /><span className="field-hint">Almeno 12 caratteri. Non riutilizzare credenziali reali o condivise.</span></label>
            <label>Ruolo
              <select onChange={(event) => setNewUser({ ...newUser, role: event.target.value })} value={newUser.role}>
                <option value="EDITOR">Editor</option>
                <option value="ADMIN">Amministratore</option>
              </select>
            </label>
          </div>
          {newUser.role === 'EDITOR' && <p className="muted-copy">L'editor parte senza permessi espliciti sulle aree; resta il privilegio minimo approvato di lettura per nome e cognome dei dipendenti.</p>}
          {createError && <p aria-live="polite" className="form-message form-message--error">{createError}</p>}
          <div className="erp-form__actions">
            <button className="button button--dark" disabled={creating} type="submit">{creating ? 'Creazione…' : 'Crea account'}</button>
          </div>
        </form>
      )}
      {loading ? <p className="empty-state">Caricamento degli account…</p> : users.length === 0 ? (
        <p className="empty-state">Nessun account registrato.</p>
      ) : (
        <div className="user-list">
          {users.map((user) => (
            <article className="user-card" key={user.id}>
              <div className="user-card__heading">
                <div>
                  <h2>{user.firstname} {user.lastname}</h2>
                  <p>{user.email}</p>
                </div>
                <span className={`status-tag status-tag--${user.accountStatus.toLowerCase()}`}>{user.accountStatus}</span>
              </div>
              {user.role === 'ADMIN' ? (
                <p className="muted-copy">Account amministratore: i permessi sono gestiti dal ruolo.</p>
              ) : (
                <>
                  <div className="permission-matrix">
                    <div className="permission-matrix__head"><span>Area</span>{resourceActions.map((action) => <span key={action}>{action}</span>)}</div>
                    {resources.map(([resource, label]) => (
                      <div className="permission-matrix__row" key={resource}>
                        <strong>{label}</strong>
                        {resourceActions.map((action) => {
                          const checked = grants[user.id]?.some((grant) => grant.resource === resource && grant.action === action) ?? false
                          return (
                            <label aria-label={`${label}: ${action}`} key={action}>
                              <input checked={checked} onChange={() => toggleGrant(user.id, resource, action)} type="checkbox" />
                            </label>
                          )
                        })}
                      </div>
                    ))}
                  </div>
                  <div className="user-card__actions">
                    {user.accountStatus === 'PENDING' ? (
                      <button className="button button--dark button--small" disabled={busyId === user.id} onClick={() => saveUserAccess(user, true)} type="button">
                        Approva con questi permessi
                      </button>
                    ) : (
                      <button className="button button--dark button--small" disabled={busyId === user.id} onClick={() => saveUserAccess(user)} type="button">
                        Salva permessi
                      </button>
                    )}
                    {user.accountStatus === 'ACTIVE' ? (
                      <button className="button button--quiet button--small" disabled={busyId === user.id} onClick={() => changeAccountStatus(user, 'SUSPENDED')} type="button">
                        Sospendi account
                      </button>
                    ) : user.accountStatus === 'SUSPENDED' ? (
                      <button className="button button--quiet button--small" disabled={busyId === user.id} onClick={() => changeAccountStatus(user, 'ACTIVE')} type="button">
                        Riattiva account
                      </button>
                    ) : null}
                  </div>
                </>
              )}
            </article>
          ))}
        </div>
      )}
    </section>
  )
}

export default function ErpLayout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const navAreas = useMemo(() => Object.entries(entityDefinitions).filter(([area]) => canOpenArea(user, area)), [user])
  const [menuOpen, setMenuOpen] = useState(false)
  const [logoutError, setLogoutError] = useState('')

  async function handleLogout() {
    setLogoutError('')
    try {
      await logout()
      navigate('/login', { replace: true })
    } catch (error) {
      console.error('Impossibile terminare la sessione:', error)
      setLogoutError('Non è stato possibile terminare la sessione. Riprova.')
    }
  }

  return (
    <div className="erp-shell">
      <header className="erp-topbar">
        <Link aria-label="Industriatech, sito pubblico" to="/"><BrandMark /></Link>
        <div className="erp-topbar__right">
          <span>{user.firstname} {user.lastname}</span>
          <button className="text-button" onClick={handleLogout} type="button">Esci</button>
        </div>
        <button
          aria-expanded={menuOpen}
          aria-label="Apri o chiudi la navigazione gestionale"
          className="erp-menu-toggle"
          onClick={() => setMenuOpen((open) => !open)}
          type="button"
        >Menu</button>
      </header>
      <div className="erp-body">
        <aside className={`erp-sidebar${menuOpen ? ' erp-sidebar--open' : ''}`}>
          <span className="eyebrow">Workspace</span>
          <nav aria-label="Navigazione gestionale">
            <NavLink end onClick={() => setMenuOpen(false)} to="/gestionale">Panoramica</NavLink>
            {navAreas.map(([area, definition]) => (
              <NavLink key={area} onClick={() => setMenuOpen(false)} to={`/gestionale/${area}`}>{definition.title}</NavLink>
            ))}
            {user.role === 'ADMIN' && <NavLink onClick={() => setMenuOpen(false)} to="/gestionale/utenti">Utenti</NavLink>}
          </nav>
          <div className="erp-sidebar__foot">
            <span>{user.role === 'ADMIN' ? 'Amministratore' : 'Account operativo'}</span>
            <span>{user.email}</span>
          </div>
        </aside>
        <main className="erp-main">
          {logoutError && <p aria-live="polite" className="form-message form-message--error">{logoutError}</p>}
          <Outlet />
        </main>
      </div>
    </div>
  )
}

export function ErpHomePage() {
  return <ErpHome />
}

export function EntityPage() {
  const { area } = useParams()
  if (!entityDefinitions[area]) return <p className="empty-state">Area non disponibile.</p>
  return <EntityManager area={area} key={area} />
}

export function UsersPage() {
  const { user } = useAuth()
  if (user.role !== 'ADMIN') return <p className="empty-state">Questa sezione è riservata agli amministratori.</p>
  return <UsersManager />
}

