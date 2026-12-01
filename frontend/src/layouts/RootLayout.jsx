import { Outlet, useMatch } from 'react-router'
import HeartbeatLine from '../components/HeartbeatLine'

export default function RootLayout() {
  const enApp = useMatch('/solicitudes/*')
  return (
    <div className={`page ${enApp ? 'page-wide' : ''}`}>
      <HeartbeatLine className="page-pulse" />
      <Outlet />
    </div>
  )
}
