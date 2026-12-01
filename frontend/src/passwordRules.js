// Mismas reglas que @PasswordSegura en el backend (authentication).
export const PASSWORD_RULES = [
  { id: 'longitud', texto: 'Entre 8 y 72 caracteres', test: (p) => p.length >= 8 && p.length <= 72 },
  { id: 'mayuscula', texto: 'Una letra mayúscula', test: (p) => /\p{Lu}/u.test(p) },
  { id: 'minuscula', texto: 'Una letra minúscula', test: (p) => /\p{Ll}/u.test(p) },
  { id: 'numero', texto: 'Un número', test: (p) => /\p{Nd}/u.test(p) },
  { id: 'especial', texto: 'Un carácter especial', test: (p) => /[^\p{L}\p{Nd}]/u.test(p) },
  { id: 'espacios', texto: 'Sin espacios', test: (p) => p.length > 0 && !/\s/.test(p) },
]

export const passwordCumple = (password) => PASSWORD_RULES.every((r) => r.test(password))
