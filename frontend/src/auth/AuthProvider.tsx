import { useCallback, useEffect, useMemo, useState, type PropsWithChildren } from 'react'
import { SESSION_KEY } from '../api/client'
import { queryClient } from '../app/queryClient'
import { loginRequest } from './authApi'
import { AuthContext } from './AuthContext'
import type { LoginRequest, Session } from './types'

function readSession(): Session | null {
  const raw = sessionStorage.getItem(SESSION_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw) as Session
  } catch {
    sessionStorage.removeItem(SESSION_KEY)
    return null
  }
}

export function AuthProvider({ children }: PropsWithChildren) {
  const [session, setSession] = useState<Session | null>(readSession)

  const logout = useCallback(() => {
    sessionStorage.removeItem(SESSION_KEY)
    setSession(null)
    queryClient.clear()
  }, [])

  const login = useCallback(async (credentials: LoginRequest) => {
    const nextSession = await loginRequest(credentials)
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(nextSession))
    setSession(nextSession)
    return nextSession
  }, [])

  useEffect(() => {
    window.addEventListener('telco:unauthorized', logout)
    return () => window.removeEventListener('telco:unauthorized', logout)
  }, [logout])

  const value = useMemo(() => ({ session, login, logout }), [session, login, logout])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
