import { request } from './http'

const BASE = '/api/eps'

export const listarMedicamentos = (token) => request(`${BASE}/medicamentos`, { token })

export const crearSolicitud = (token, solicitud) =>
  request(`${BASE}/solicitudes`, { method: 'POST', body: solicitud, token })

/**
 * @param {{page?: number, size?: number, q?: string, sort?: 'fecha'|'medicamento'|'tipo', dir?: 'asc'|'desc'}} opciones
 */
export const listarSolicitudes = (token, { page = 0, size = 10, q = '', sort = 'fecha', dir = 'desc' } = {}) => {
  const params = new URLSearchParams({ page, size, sort, dir })
  if (q.trim()) params.set('q', q.trim())
  return request(`${BASE}/solicitudes?${params}`, { token })
}
