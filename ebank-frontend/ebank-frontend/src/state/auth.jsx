import React, { createContext, useContext, useMemo, useState } from 'react'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [token, setToken] = useState(localStorage.getItem('token') || '')
  const [role, setRole] = useState(localStorage.getItem('role') || '')
  const [login, setLogin] = useState(localStorage.getItem('login') || '')

  const isAuthenticated = !!token

  const value = useMemo(() => ({
    token, role, login, isAuthenticated,
    setAuth: ({ token, role, login }) => {
      setToken(token || '')
      setRole(role || '')
      setLogin(login || '')
      if (token) localStorage.setItem('token', token); else localStorage.removeItem('token')
      if (role) localStorage.setItem('role', role); else localStorage.removeItem('role')
      if (login) localStorage.setItem('login', login); else localStorage.removeItem('login')
    },
    logout: () => {
      setToken(''); setRole(''); setLogin('')
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('login')
    }
  }), [token, role, login, isAuthenticated])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider')
  return ctx
}
