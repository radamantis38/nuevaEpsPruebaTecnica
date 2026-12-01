const KEY = 'eps_session'

export function guardarSesion({ token, usuario }) {
  localStorage.setItem(KEY, JSON.stringify({ token, usuario }))
}

export function obtenerSesion() {
  try {
    return JSON.parse(localStorage.getItem(KEY))
  } catch {
    return null
  }
}

export function cerrarSesion() {
  localStorage.removeItem(KEY)
}
