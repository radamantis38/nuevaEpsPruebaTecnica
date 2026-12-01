import { useAuth } from '../auth/AuthContext'
import SolicitudForm from '../components/SolicitudForm'

export default function NuevaSolicitudPage() {
  const { sesion } = useAuth()
  return <SolicitudForm token={sesion.token} />
}
