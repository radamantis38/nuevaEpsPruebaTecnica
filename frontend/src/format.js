const fechaFormatter = new Intl.DateTimeFormat('es-CO', { dateStyle: 'medium', timeStyle: 'short' })

export const formatearFecha = (iso) => (iso ? fechaFormatter.format(new Date(iso)) : '')

export const etiquetaTipo = (tipo) => (tipo === 'NO_POS' ? 'NO POS' : 'POS')
