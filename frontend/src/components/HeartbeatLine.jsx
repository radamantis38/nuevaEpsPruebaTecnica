// Efecto "Pulsar" del pen "ECG heartbeat pulse" (Ace-Nectar, CodePen):
// una línea base tenue (sombra) y el mismo trazo animado con stroke-dasharray/dashoffset.
const ECG_PATH =
  'M0,90L250,90Q257,60 262,87T267,95 270,88 273,92t6,35 7,-60T290,127 297,107' +
  's2,-11 10,-10 1,1 8,-10T319,95c6,4 8,-6 10,-17s2,10 9,11h210'

/** Línea de pulso cardíaco animada. Con "reducir movimiento" se muestra estática. */
export default function HeartbeatLine({ className = '', duracion = 2.5 }) {
  return (
    <svg
      className={`heartbeat ${className}`}
      viewBox="0 20 560 192"
      preserveAspectRatio="xMidYMid meet"
      role="img"
      aria-label="Línea de pulso cardíaco"
      style={{ '--ecg-duracion': `${duracion}s` }}
    >
      <path className="heartbeat-base" d={ECG_PATH} />
      <path className="heartbeat-pulso" d={ECG_PATH} />
    </svg>
  )
}
