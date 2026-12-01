import { NavLink, Outlet, useNavigate } from 'react-router'
import { useAuth } from '../auth/AuthContext'

const tabClass = ({ isActive }) => `tab ${isActive ? 'active' : ''}`

export default function AppLayout() {
  const { sesion, logout } = useAuth()
  const navigate = useNavigate()

  const onLogout = () => {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <main className="card wide">
      <header className="topbar">
        <div>
          <strong>{sesion.usuario.nombre}</strong>
          <div className="muted small">{sesion.usuario.email}</div>
        </div>
        <button type="button" className="secondary" onClick={onLogout}>Cerrar sesión</button>
      </header>

      <nav className="tabs">
        <NavLink to="/solicitudes/nueva" className={tabClass}>Nueva solicitud</NavLink>
        <NavLink to="/solicitudes" end className={tabClass}>Mis solicitudes</NavLink>
      </nav>

      <Outlet />
    </main>
  )
}
