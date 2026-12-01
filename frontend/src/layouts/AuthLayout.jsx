import { NavLink, Outlet } from 'react-router'

const tabClass = ({ isActive }) => `tab ${isActive ? 'active' : ''}`

export default function AuthLayout() {
  return (
    <main className="card">
      <h1>Nueva EPS · Medicamentos</h1>
      <nav className="tabs">
        <NavLink to="/login" className={tabClass}>Ingresar</NavLink>
        <NavLink to="/registro" className={tabClass}>Registrarse</NavLink>
      </nav>
      <Outlet />
    </main>
  )
}
