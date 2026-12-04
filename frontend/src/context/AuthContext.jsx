import { useCallback, useEffect, useMemo, useState } from 'react'
import { apiRequest } from '../api.js'
import { AuthContext } from './auth-context.js'

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let active = true
    apiRequest('/auth/me')
      .then((currentUser) => {
        if (active) setUser(currentUser)
      })
      .catch((error) => {
        if (error.status === 401 || error.status === 403) {
          if (active) setUser(null)
          return
        }
        console.error('Impossibile verificare la sessione:', error)
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [])

  const login = useCallback(async (credentials) => {
    const authenticatedUser = await apiRequest('/auth/login', {
      method: 'POST',
      body: credentials,
    })
    setUser(authenticatedUser)
    return authenticatedUser
  }, [])

  const register = useCallback((details) => apiRequest('/auth/register', {
    method: 'POST',
    body: details,
  }), [])

  const logout = useCallback(async () => {
    await apiRequest('/auth/logout', { method: 'POST' })
    setUser(null)
  }, [])

  const value = useMemo(() => ({
    user,
    loading,
    login,
    register,
    logout,
  }), [user, loading, login, register, logout])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
