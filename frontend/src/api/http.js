/**
 * Error de API con el mensaje general y los errores por campo que devuelve el backend.
 */
export class ApiError extends Error {
  constructor(status, mensaje, errores = {}) {
    super(mensaje)
    this.status = status
    this.errores = errores
  }
}

/** Evento global que se emite cuando una petición autenticada recibe 401 (token vencido o inválido). */
export const SESION_EXPIRADA = 'eps:sesion-expirada'

export async function request(url, { method = 'GET', body, token } = {}) {
  const headers = { 'Content-Type': 'application/json' }
  if (token) headers.Authorization = `Bearer ${token}`

  let response
  try {
    response = await fetch(url, {
      method,
      headers,
      body: body ? JSON.stringify(body) : undefined,
    })
  } catch {
    throw new ApiError(0, 'No fue posible conectar con el servidor')
  }

  const data = await response.json().catch(() => null)
  if (!response.ok) {
    if (response.status === 401 && token) {
      window.dispatchEvent(new Event(SESION_EXPIRADA))
    }
    throw new ApiError(
      response.status,
      data?.mensaje ?? `Error ${response.status}`,
      data?.errores ?? {},
    )
  }
  return data
}
