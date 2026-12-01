import { useEffect, useMemo, useState } from 'react'
import { useSearchParams } from 'react-router'
import { listarSolicitudes } from '../api/epsApi'
import { etiquetaTipo, formatearFecha } from '../format'

const TAMANO_PAGINA = 5
const ESPERA_BUSQUEDA_MS = 350

function SortHeader({ campo, consulta, onOrdenar, children }) {
  const activo = consulta.sort === campo
  const flecha = activo ? (consulta.dir === 'asc' ? '▲' : '▼') : '↕'
  return (
    <th aria-sort={activo ? (consulta.dir === 'asc' ? 'ascending' : 'descending') : 'none'}>
      <button type="button" className={`sort ${activo ? 'active' : ''}`} onClick={() => onOrdenar(campo)}>
        {children} <span aria-hidden="true">{flecha}</span>
      </button>
    </th>
  )
}

const ORDENES = ['fecha', 'medicamento', 'tipo']
const dirPorDefecto = (sort) => (sort === 'fecha' ? 'desc' : 'asc')

/** Lee la consulta desde la URL (?pagina=2&q=ina&orden=medicamento&dir=asc), con valores seguros. */
function leerConsulta(params) {
  const sort = ORDENES.includes(params.get('orden')) ? params.get('orden') : 'fecha'
  const dir = ['asc', 'desc'].includes(params.get('dir')) ? params.get('dir') : dirPorDefecto(sort)
  const pagina = Number.parseInt(params.get('pagina') ?? '1', 10)
  return {
    page: Number.isFinite(pagina) && pagina > 0 ? pagina - 1 : 0,
    size: TAMANO_PAGINA,
    q: (params.get('q') ?? '').trim(),
    sort,
    dir,
  }
}

/** Escribe la consulta en la URL omitiendo los valores por defecto. */
function escribirConsulta({ page, q, sort, dir }) {
  const params = new URLSearchParams()
  if (page > 0) params.set('pagina', String(page + 1))
  if (q) params.set('q', q)
  if (sort !== 'fecha') params.set('orden', sort)
  if (dir !== dirPorDefecto(sort)) params.set('dir', dir)
  return params
}

export default function SolicitudesList({ token }) {
  const [searchParams, setSearchParams] = useSearchParams()
  const consulta = useMemo(() => leerConsulta(searchParams), [searchParams])
  const clave = JSON.stringify(consulta)

  const [resultado, setResultado] = useState(null)
  const [texto, setTexto] = useState(consulta.q)
  const [qPrevio, setQPrevio] = useState(consulta.q)

  // Si la búsqueda cambia desde la URL (Atrás/Adelante), sincroniza el campo de texto
  if (consulta.q !== qPrevio) {
    setQPrevio(consulta.q)
    setTexto(consulta.q)
  }

  const actualizarConsulta = (cambios, opciones) =>
    setSearchParams(escribirConsulta({ ...consulta, ...cambios }), opciones)

  // Búsqueda con espera: actualiza la URL cuando el usuario deja de escribir
  useEffect(() => {
    if (texto.trim() === consulta.q) return
    const timer = setTimeout(() => {
      setSearchParams(escribirConsulta({ ...consulta, q: texto.trim(), page: 0 }), { replace: true })
    }, ESPERA_BUSQUEDA_MS)
    return () => clearTimeout(timer)
  }, [texto, consulta, setSearchParams])

  useEffect(() => {
    let activo = true
    listarSolicitudes(token, JSON.parse(clave))
      .then((datos) => activo && setResultado({ clave, datos, error: '' }))
      .catch((err) => activo && setResultado((r) => ({ clave, datos: r?.datos ?? null, error: err.message })))
    return () => { activo = false }
  }, [token, clave])

  const cargando = resultado?.clave !== clave
  const datos = resultado?.datos ?? null
  const error = cargando ? '' : resultado?.error

  // Mismo campo: invierte la dirección. Campo nuevo: fecha empieza en desc, el resto en asc.
  const ordenarPor = (campo) => {
    const dir = consulta.sort === campo
      ? (consulta.dir === 'asc' ? 'desc' : 'asc')
      : dirPorDefecto(campo)
    actualizarConsulta({ sort: campo, dir, page: 0 })
  }

  const irAPagina = (page) => actualizarConsulta({ page })

  const sinFiltro = !consulta.q
  const vacio = datos && datos.totalElements === 0

  return (
    <>
      <div className="list-header">
        <h2>Mis solicitudes</h2>
        <input
          type="search"
          className="search"
          placeholder="Buscar por medicamento…"
          aria-label="Buscar por medicamento"
          value={texto}
          maxLength={100}
          onChange={(e) => setTexto(e.target.value)}
        />
      </div>

      {error && <div className="alert error">{error}</div>}
      {!datos && !error && <p className="muted">Cargando solicitudes…</p>}

      {vacio && (
        <p className="muted">
          {sinFiltro ? 'Aún no has registrado solicitudes.' : `No hay solicitudes con medicamentos que coincidan con “${consulta.q}”.`}
        </p>
      )}

      {datos && !vacio && datos.content.length === 0 && (
        <p className="muted">
          La página {datos.page + 1} no existe.{' '}
          <button type="button" className="link" onClick={() => irAPagina(0)}>Ir a la primera página</button>
        </p>
      )}

      {datos && !vacio && datos.content.length > 0 && (
        <>
          <div className={`table-wrap ${cargando ? 'loading' : ''}`}>
            <table>
              <thead>
                <tr>
                  <th>#</th>
                  <SortHeader campo="fecha" consulta={consulta} onOrdenar={ordenarPor}>Fecha</SortHeader>
                  <SortHeader campo="medicamento" consulta={consulta} onOrdenar={ordenarPor}>Medicamento</SortHeader>
                  <SortHeader campo="tipo" consulta={consulta} onOrdenar={ordenarPor}>Tipo</SortHeader>
                  <th>N.º orden</th>
                  <th>Contacto</th>
                </tr>
              </thead>
              <tbody>
                {datos.content.map((s) => (
                  <tr key={s.id}>
                    <td>{s.id}</td>
                    <td className="nowrap">{formatearFecha(s.fechaCreacion)}</td>
                    <td>
                      {s.medicamento.nombre}
                      <div className="muted small">{s.medicamento.presentacion}</div>
                    </td>
                    <td><span className={`badge ${s.medicamento.tipo}`}>{etiquetaTipo(s.medicamento.tipo)}</span></td>
                    <td>{s.numeroOrden ?? '—'}</td>
                    <td>
                      {s.correo ? (
                        <>
                          {s.direccion}
                          <div className="muted small">{s.telefono} · {s.correo}</div>
                        </>
                      ) : '—'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <nav className="pagination" aria-label="Paginación">
            <button type="button" onClick={() => irAPagina(datos.page - 1)} disabled={datos.first || cargando}>Anterior</button>
            <span>Página {datos.page + 1} de {datos.totalPages} · {datos.totalElements} solicitudes</span>
            <button type="button" onClick={() => irAPagina(datos.page + 1)} disabled={datos.last || cargando}>Siguiente</button>
          </nav>
        </>
      )}
    </>
  )
}
