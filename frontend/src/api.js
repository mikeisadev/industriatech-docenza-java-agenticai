const API_BASE = '/api'

async function readResponse(response) {
  if (response.status === 204) return null

  const contentType = response.headers.get('content-type') ?? ''
  const isJson = contentType.includes('application/json') || contentType.includes('+json')
  const payload = isJson
    ? await response.json()
    : await response.text()

  if (!response.ok) {
    const message = payload && typeof payload === 'object'
      ? payload.detail ?? payload.message
      : contentType.includes('text/html')
        ? ''
        : payload
    const error = new Error(message || `Richiesta non riuscita (${response.status})`)
    error.status = response.status
    throw error
  }

  return payload
}

export async function fetchCsrfToken() {
  const response = await fetch(`${API_BASE}/auth/csrf`, {
    credentials: 'same-origin',
  })
  const payload = await readResponse(response)
  if (!payload || typeof payload.token !== 'string' || payload.token.length === 0) {
    throw new Error('Il server non ha restituito un token CSRF valido.')
  }
  return payload.token
}

export async function apiRequest(path, options = {}) {
  const method = (options.method ?? 'GET').toUpperCase()
  const headers = new Headers(options.headers)
  let body = options.body

  if (body && typeof body !== 'string' && !(body instanceof FormData)) {
    headers.set('Content-Type', 'application/json')
    body = JSON.stringify(body)
  }

  if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {
    headers.set('X-XSRF-TOKEN', await fetchCsrfToken())
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    method,
    headers,
    body,
    credentials: 'same-origin',
  })

  return readResponse(response)
}
