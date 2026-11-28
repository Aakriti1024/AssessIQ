import { clearAuth, getToken } from './auth'

const API_BASE_URL = '/api'

export async function apiRequest(endpoint, options = {}) {
  const token = getToken()

  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  }

  if (token) {
    headers.Authorization = `Bearer ${token}`
  }

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers,
  })

  if (response.status === 401) {
    clearAuth()
    if (window.location.pathname !== '/login') {
      window.location.assign('/login')
    }
    throw new Error('Session expired. Please sign in again.')
  }

  const contentType = response.headers.get('content-type') || ''

  const data = contentType.includes('application/json')
    ? await response.json()
    : await response.text()

  if (!response.ok) {
    throw new Error(
      typeof data === 'string'
        ? data || `Request failed (${response.status})`
        : data.message || `Request failed (${response.status})`
    )
  }

  return data
}
