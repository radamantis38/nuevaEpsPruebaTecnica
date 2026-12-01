import { useLocation, useNavigate } from 'react-router'
import { useAuth } from '../auth/AuthContext'
import LoginForm from '../components/LoginForm'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const { state } = useLocation()

  const onLogin = (respuesta) => {
    login(respuesta)
    // Vuelve a la página protegida que se intentó abrir, o a la principal
    const destino = state?.desde?.pathname
      ? `${state.desde.pathname}${state.desde.search ?? ''}`
      : '/solicitudes/nueva'
    navigate(destino, { replace: true })
  }

  return (
    <LoginForm
      key={state?.email ?? 'login'}
      emailInicial={state?.email ?? ''}
      aviso={state?.aviso}
      onLogin={onLogin}
    />
  )
}
