export function homePathForRole(role) {
  const normalized = String(role || '')
    .toUpperCase()
    .replace(/^ROLE_/, '')

  if (normalized === 'ADMIN') return '/admin'
  if (normalized === 'TEACHER') return '/teacher'
  if (normalized === 'STUDENT') return '/student'
  return '/login'
}
