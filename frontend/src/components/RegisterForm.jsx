import { useState } from 'react'
import { register } from '../api/authApi'
import Field from './Field'
import PasswordChecklist from './PasswordChecklist'
import { passwordCumple } from '../passwordRules'

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const INICIAL = { nombre: '', email: '', password: '', confirmar: '' }

function validar(form) {
  const errores = {}
  if (!form.nombre.trim()) errores.nombre = 'El nombre es obligatorio'
  if (!form.email.trim()) errores.email = 'El correo es obligatorio'
  else if (!EMAIL_RE.test(form.email)) errores.email = 'El correo no tiene un formato válido'
  if (!form.password) errores.password = 'La contraseña es obligatoria'
  else if (!passwordCumple(form.password)) errores.password = 'La contraseña no cumple todos los requisitos'
  if (form.confirmar !== form.password) errores.confirmar = 'Las contraseñas no coinciden'
  return errores
}

export default function RegisterForm({ onRegistrado }) {
  const [form, setForm] = useState(INICIAL)
  const [errores, setErrores] = useState({})
  const [mensaje, setMensaje] = useState('')
  const [enviando, setEnviando] = useState(false)

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const onSubmit = async (e) => {
    e.preventDefault()
    setMensaje('')
    const erroresLocales = validar(form)
    setErrores(erroresLocales)
    if (Object.keys(erroresLocales).length) return

    setEnviando(true)
    try {
      const usuario = await register(form)
      onRegistrado(usuario)
    } catch (err) {
      setErrores(err.errores ?? {})
      setMensaje(err.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <form onSubmit={onSubmit} noValidate>
      <h2>Crear cuenta</h2>
      {mensaje && <div className="alert error">{mensaje}</div>}
      <Field label="Nombre" name="nombre" value={form.nombre} onChange={onChange} error={errores.nombre} autoComplete="name" />
      <Field label="Correo electrónico" name="email" type="email" value={form.email} onChange={onChange} error={errores.email} autoComplete="email" />
      <Field label="Contraseña" name="password" type="password" value={form.password} onChange={onChange} error={errores.password} autoComplete="new-password" />
      <PasswordChecklist password={form.password} />
      <Field label="Confirmar contraseña" name="confirmar" type="password" value={form.confirmar} onChange={onChange} error={errores.confirmar} autoComplete="new-password" />
      <button type="submit" disabled={enviando}>{enviando ? 'Registrando…' : 'Registrarme'}</button>
    </form>
  )
}
