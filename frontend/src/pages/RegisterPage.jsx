import { useNavigate } from 'react-router'
import RegisterForm from '../components/RegisterForm'

export default function RegisterPage() {
  const navigate = useNavigate()

  const onRegistrado = (usuario) =>
    navigate('/login', {
      state: { email: usuario.email, aviso: `Cuenta creada para ${usuario.email}. Ya puedes iniciar sesión.` },
    })

  return <RegisterForm onRegistrado={onRegistrado} />
}
