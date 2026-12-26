import { useCallback, useEffect, useMemo, useState } from 'react'
import { setAccessToken, setUnauthorizedHandler } from '../services/apiClient'
import * as authService from '../services/authService'

import AuthContext from './context'

const STORAGE_KEY = 'shopflow.session'

function readSession() {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

const restoredSession = readSession()
setAccessToken(restoredSession?.accessToken ?? null)

export function AuthProvider({ children }) {
  const [session, setSession] = useState(restoredSession)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    setAccessToken(session?.accessToken ?? null)
  }, [session])

  const clearSession = useCallback(() => {
    window.localStorage.removeItem(STORAGE_KEY)
    setSession(null)
    setAccessToken(null)
  }, [])

  useEffect(() => {
    setUnauthorizedHandler(clearSession)
    return () => setUnauthorizedHandler(null)
  }, [clearSession])

  const signIn = useCallback(async (email, password) => {
    setLoading(true)
    try {
      const result = await authService.login(email, password)
      const nextSession = {
        accessToken: result.accessToken,
        refreshToken: result.refreshToken,
        user: result.user,
      }
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(nextSession))
      setSession(nextSession)
      setAccessToken(nextSession.accessToken)
      return nextSession.user
    } finally {
      setLoading(false)
    }
  }, [])

  const signOut = useCallback(async () => {
    const current = session
    clearSession()
    if (current?.refreshToken) {
      try {
        await authService.logout(current.refreshToken)
      } catch {
        return
      }
    }
  }, [session, clearSession])

  const value = useMemo(
    () => ({
      user: session?.user ?? null,
      isAuthenticated: Boolean(session?.accessToken),
      isManager: session?.user?.role === 'MANAGER',
      loading,
      signIn,
      signOut,
    }),
    [session, loading, signIn, signOut],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
