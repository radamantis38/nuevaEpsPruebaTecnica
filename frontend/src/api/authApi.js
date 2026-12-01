import { request } from './http'

const BASE = '/api/auth'

export const register = ({ nombre, email, password }) =>
  request(`${BASE}/register`, { method: 'POST', body: { nombre, email, password } })

export const login = ({ email, password }) =>
  request(`${BASE}/login`, { method: 'POST', body: { email, password } })
