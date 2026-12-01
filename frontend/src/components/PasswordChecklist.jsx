import { PASSWORD_RULES } from '../passwordRules'

export default function PasswordChecklist({ password }) {
  return (
    <ul className="checklist" aria-label="Requisitos de la contraseña">
      {PASSWORD_RULES.map((regla) => {
        const ok = regla.test(password)
        return (
          <li key={regla.id} className={ok ? 'ok' : undefined}>
            <span aria-hidden="true">{ok ? '✓' : '○'}</span> {regla.texto}
          </li>
        )
      })}
    </ul>
  )
}
