const TOKEN_KEY = 'assessiq_token'
const USER_KEY = 'assessiq_user'

export function saveAuth(loginData) {
  localStorage.setItem(TOKEN_KEY, loginData.token)
  localStorage.setItem(
    USER_KEY,
    JSON.stringify({
      userId: loginData.userId,
      fullName: loginData.fullName,
      role: String(loginData.role || '').toUpperCase().replace(/^ROLE_/, ''),
      organizationId: loginData.organizationId,
    })
  )
}

export function clearAuth() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function getUser() {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export function isAuthenticated() {
  return Boolean(getToken())
}

export function getRole() {
  return getUser()?.role || null
}
