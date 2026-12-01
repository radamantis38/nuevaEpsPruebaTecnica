import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { crearSolicitud, listarMedicamentos } from '../api/epsApi'
import { etiquetaTipo } from '../format'
import Field from './Field'

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const TELEFONO_RE = /^\+?\d{7,15}$/
const INICIAL = { medicamentoId: '', numeroOrden: '', direccion: '', telefono: '', correo: '' }

function validar(form, esNoPos) {
  const errores = {}
  if (!form.medicamentoId) errores.medicamentoId = 'Debe seleccionar un medicamento'
  if (!esNoPos) return errores

  if (!form.numeroOrden.trim()) errores.numeroOrden = 'El número de orden es obligatorio'
  if (!form.direccion.trim()) errores.direccion = 'La dirección es obligatoria'
  if (!form.telefono.trim()) errores.telefono = 'El teléfono es obligatorio'
  else if (!TELEFONO_RE.test(form.telefono.trim())) errores.telefono = 'Debe tener entre 7 y 15 dígitos (puede iniciar con +)'
  if (!form.correo.trim()) errores.correo = 'El correo es obligatorio'
  else if (!EMAIL_RE.test(form.correo.trim())) errores.correo = 'El correo no tiene un formato válido'
  return errores
}

export default function SolicitudForm({ token, onCreada }) {
  const [medicamentos, setMedicamentos] = useState([])
  const [cargando, setCargando] = useState(true)
  const [form, setForm] = useState(INICIAL)
  const [errores, setErrores] = useState({})
  const [mensaje, setMensaje] = useState(null)
  const [enviando, setEnviando] = useState(false)

  useEffect(() => {
    listarMedicamentos(token)
      .then(setMedicamentos)
      .catch((err) => setMensaje({ tipo: 'error', texto: err.message }))
      .finally(() => setCargando(false))
  }, [token])

  const seleccionado = medicamentos.find((m) => String(m.id) === form.medicamentoId)
  const esNoPos = seleccionado?.tipo === 'NO_POS'

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const onSubmit = async (e) => {
    e.preventDefault()
    setMensaje(null)
    const erroresLocales = validar(form, esNoPos)
    setErrores(erroresLocales)
    if (Object.keys(erroresLocales).length) return

    const payload = { medicamentoId: Number(form.medicamentoId) }
    if (esNoPos) {
      payload.numeroOrden = form.numeroOrden.trim()
      payload.direccion = form.direccion.trim()
      payload.telefono = form.telefono.trim()
      payload.correo = form.correo.trim()
    }

    setEnviando(true)
    try {
      const creada = await crearSolicitud(token, payload)
      setForm(INICIAL)
      setErrores({})
      setMensaje({ tipo: 'success', texto: `Solicitud #${creada.id} registrada para ${creada.medicamento.nombre}.` })
      onCreada?.(creada)
    } catch (err) {
      setErrores(err.errores ?? {})
      setMensaje({ tipo: 'error', texto: err.message })
    } finally {
      setEnviando(false)
    }
  }

  return (
    <form onSubmit={onSubmit} noValidate>
      <h2>Nueva solicitud de medicamento</h2>
      {mensaje && (
        <div className={`alert ${mensaje.tipo}`}>
          {mensaje.texto}
          {mensaje.tipo === 'success' && <> <Link to="/solicitudes">Ver mis solicitudes</Link></>}
        </div>
      )}

      <div className="field">
        <label htmlFor="medicamentoId">Medicamento</label>
        <select
          id="medicamentoId"
          name="medicamentoId"
          value={form.medicamentoId}
          onChange={onChange}
          disabled={cargando}
          aria-invalid={Boolean(errores.medicamentoId)}
          className={errores.medicamentoId ? 'invalid' : undefined}
        >
          <option value="">{cargando ? 'Cargando medicamentos…' : 'Seleccione un medicamento'}</option>
          {medicamentos.map((m) => (
            <option key={m.id} value={m.id}>
              {m.nombre} · {m.presentacion} ({etiquetaTipo(m.tipo)})
            </option>
          ))}
        </select>
        {errores.medicamentoId && <span className="field-error">{errores.medicamentoId}</span>}
      </div>

      {seleccionado && (
        <p className="muted small">
          Código {seleccionado.codigo} · <span className={`badge ${seleccionado.tipo}`}>{etiquetaTipo(seleccionado.tipo)}</span>
        </p>
      )}

      {esNoPos && (
        <fieldset className="nopos">
          <legend>Información adicional (medicamento NO POS)</legend>
          <Field label="Número de orden" name="numeroOrden" value={form.numeroOrden} onChange={onChange} error={errores.numeroOrden} />
          <Field label="Dirección" name="direccion" value={form.direccion} onChange={onChange} error={errores.direccion} autoComplete="street-address" />
          <Field label="Teléfono" name="telefono" type="tel" value={form.telefono} onChange={onChange} error={errores.telefono} autoComplete="tel" />
          <Field label="Correo electrónico" name="correo" type="email" value={form.correo} onChange={onChange} error={errores.correo} autoComplete="email" />
        </fieldset>
      )}

      <button type="submit" disabled={enviando || cargando}>{enviando ? 'Enviando…' : 'Registrar solicitud'}</button>
    </form>
  )
}
