import { useState } from 'react'

function EyeIcon({ tachado }) {
  return (
    <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" strokeWidth="2"
         strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12Z" />
      <circle cx="12" cy="12" r="3" />
      {tachado && <path d="M3 3l18 18" />}
    </svg>
  )
}

export default function Field({ label, name, type = 'text', value, onChange, error, autoComplete }) {
  const esPassword = type === 'password'
  const [visible, setVisible] = useState(false)

  return (
    <div className="field">
      <label htmlFor={name}>{label}</label>
      <div className={esPassword ? 'input-password' : undefined}>
        <input
          id={name}
          name={name}
          type={esPassword && visible ? 'text' : type}
          value={value}
          onChange={onChange}
          autoComplete={autoComplete}
          aria-invalid={Boolean(error)}
          className={error ? 'invalid' : undefined}
        />
        {esPassword && (
          <button
            type="button"
            className="toggle-password"
            onClick={() => setVisible((v) => !v)}
            aria-label={visible ? 'Ocultar contraseña' : 'Mostrar contraseña'}
            aria-pressed={visible}
            aria-controls={name}
            title={visible ? 'Ocultar contraseña' : 'Mostrar contraseña'}
          >
            <EyeIcon tachado={visible} />
          </button>
        )}
      </div>
      {error && <span className="field-error">{error}</span>}
    </div>
  )
}
