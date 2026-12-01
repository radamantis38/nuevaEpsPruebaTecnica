import { Navigate, Route, Routes } from 'react-router'
import { useAuth } from './auth/AuthContext'
import { PublicOnly, RequireAuth } from './auth/RouteGuards'
import AppLayout from './layouts/AppLayout'
import AuthLayout from './layouts/AuthLayout'
import RootLayout from './layouts/RootLayout'
import LoginPage from './pages/LoginPage'
import NotFoundPage from './pages/NotFoundPage'
import NuevaSolicitudPage from './pages/NuevaSolicitudPage'
import RegisterPage from './pages/RegisterPage'
import SolicitudesPage from './pages/SolicitudesPage'

function Inicio() {
  const { sesion } = useAuth()
  return <Navigate to={sesion ? '/solicitudes/nueva' : '/login'} replace />
}

export default function App() {
  return (
    <Routes>
      <Route element={<RootLayout />}>
        <Route index element={<Inicio />} />

        <Route element={<PublicOnly />}>
          <Route element={<AuthLayout />}>
            <Route path="login" element={<LoginPage />} />
            <Route path="registro" element={<RegisterPage />} />
          </Route>
        </Route>

        <Route element={<RequireAuth />}>
          <Route path="solicitudes" element={<AppLayout />}>
            <Route index element={<SolicitudesPage />} />
            <Route path="nueva" element={<NuevaSolicitudPage />} />
          </Route>
        </Route>

        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}
