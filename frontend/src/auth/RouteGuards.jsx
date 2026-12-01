import { Navigate, Outlet, useLocation } from 'react-router'
import { useAuth } from './AuthContext'

/** Rutas que requieren sesión: si no hay, redirige a /login recordando a dónde quería ir. */
export function RequireAuth() {
  const { sesion } = useAuth()
  const location = useLocation()
  if (!sesion) return <Navigate to="/login" replace state={{ desde: location }} />
  return <Outlet />
}

/** Rutas solo para visitantes (login/registro): con sesión activa, envía a la app. */
export function PublicOnly() {
  const { sesion } = useAuth()
  if (sesion) return <Navigate to="/solicitudes/nueva" replace />
  return <Outlet />
}
