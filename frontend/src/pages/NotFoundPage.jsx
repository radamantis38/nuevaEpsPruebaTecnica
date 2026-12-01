import { Link } from 'react-router'

export default function NotFoundPage() {
  return (
    <main className="card">
      <h2>Página no encontrada</h2>
      <p className="muted">La dirección que buscas no existe.</p>
      <Link to="/" className="button-link">Ir al inicio</Link>
    </main>
  )
}
