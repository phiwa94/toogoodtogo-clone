
const API_URL = '/api'

async function request(endpoint, options = {}) {
  const token = sessionStorage.getItem('token')

  const response = await fetch(`${API_URL}${endpoint}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({}))

    throw new Error(
      error.message || `Request failed (${response.status})`
    )
  }

  if (response.status === 204) return null

  return response.json()
}

export function login(email, password) {
  return request('/auth/token', {
    method: 'POST',
    body: JSON.stringify({
      username: email,
      password,
    }),
  })
}

export function register(user) {
  return request('/users', {
    method: 'POST',
    body: JSON.stringify(user),
  })
}

export function getOffers() {
  return request('/offers')
}

export function getStores() {
  return request('/stores')
}
