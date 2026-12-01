import { useState } from 'react'
import { login } from '../api/authApi'
import Field from './Field'

export default function LoginForm({ emailInicial = '', aviso, onLogin }) {
  const [form, setForm] = useState({ email: emailInicial, password: '' })
  const [errores, setErrores] = useState({})
  const [mensaje, setMensaje] = useState('')
  const [enviando, setEnviando] = useState(false)

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const onSubmit = async (e) => {
    e.preventDefault()
    setMensaje('')
    const erroresLocales = {}
    if (!form.email.trim()) erroresLocales.email = 'El correo es obligatorio'
    if (!form.password) erroresLocales.password = 'La contraseña es obligatoria'
    setErrores(erroresLocales)
    if (Object.keys(erroresLocales).length) return

    setEnviando(true)
    try {
      onLogin(await login(form))
    } catch (err) {
      setErrores(err.errores ?? {})
      setMensaje(err.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <form onSubmit={onSubmit} noValidate>
      <h2>Iniciar sesión</h2>
      {aviso && !mensaje && <div className="alert info">{aviso}</div>}
      {mensaje && <div className="alert error">{mensaje}</div>}
      <Field label="Correo electrónico" name="email" type="email" value={form.email} onChange={onChange} error={errores.email} autoComplete="email" />
      <Field label="Contraseña" name="password" type="password" value={form.password} onChange={onChange} error={errores.password} autoComplete="current-password" />
      <button type="submit" disabled={enviando}>{enviando ? 'Ingresando…' : 'Ingresar'}</button>
    </form>
  )
}
