import { createContext, useContext } from 'react'

export const AuthContext = createContext(null)

/** @returns {{ sesion: object|null, login: Function, logout: Function }} */
export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth debe usarse dentro de <AuthProvider>')
  return ctx
}
