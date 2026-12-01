import { useAuth } from '../auth/AuthContext'
import SolicitudesList from '../components/SolicitudesList'

export default function SolicitudesPage() {
  const { sesion } = useAuth()
  return <SolicitudesList token={sesion.token} />
}
