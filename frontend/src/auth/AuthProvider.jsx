import { useCallback, useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router'
import { SESION_EXPIRADA } from '../api/http'
import { cerrarSesion, guardarSesion, obtenerSesion } from '../session'
import { AuthContext } from './AuthContext'

export default function AuthProvider({ children }) {
  const [sesion, setSesion] = useState(obtenerSesion)
  const navigate = useNavigate()

  const login = useCallback((respuesta) => {
    guardarSesion(respuesta)
    setSesion(respuesta)
  }, [])

  const logout = useCallback(() => {
    cerrarSesion()
    setSesion(null)
  }, [])

  // Si el backend responde 401 con un token, la sesión expiró: volver al login con aviso
  useEffect(() => {
    const onExpirada = () => {
      logout()
      navigate('/login', { replace: true, state: { aviso: 'Tu sesión expiró. Inicia sesión nuevamente.' } })
    }
    window.addEventListener(SESION_EXPIRADA, onExpirada)
    return () => window.removeEventListener(SESION_EXPIRADA, onExpirada)
  }, [logout, navigate])

  const value = useMemo(() => ({ sesion, login, logout }), [sesion, login, logout])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
