import { createContext, useContext, useEffect, useState } from 'react'
import { apiPost } from '../api/client.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem('user')) || null
    } catch {
      return null
    }
  })
  const [token, setToken] = useState(() => localStorage.getItem('token') || null)

  useEffect(() => {
    if (token) localStorage.setItem('token', token)
    else localStorage.removeItem('token')
    if (user) localStorage.setItem('user', JSON.stringify(user))
    else localStorage.removeItem('user')
  }, [token, user])

  async function login(email, password) {
    const data = await apiPost('/auth/login', { email, password })
    setToken(data.token)
    setUser({ id: data.id, name: data.name, email: data.email, role: data.role })
    return data
  }

  async function register(payload) {
    const data = await apiPost('/auth/register', payload)
    setToken(data.token)
    setUser({ id: data.id, name: data.name, email: data.email, role: data.role })
    return data
  }

  function logout() {
    setToken(null)
    setUser(null)
  }

  const value = { user, token, login, register, logout }
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  return useContext(AuthContext)
}
