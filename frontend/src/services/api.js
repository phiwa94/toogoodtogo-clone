
import { logout } from '@/services/auth'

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

    if (response.status === 401 && endpoint !== '/auth/token') {
      logout()
      throw new Error('Your session has expired. Please log in again.')
    }

    if (response.status === 403) {
      throw new Error('You do not have permission to perform this action.')
    }

    throw new Error(
      error.message || `Request failed (${response.status})`
    )
  }

  if (response.status === 204) {
    return null
  }

  return response.json()
}

// Authentication

export function login(email, password) {
  return request('/auth/token', {
    method: 'POST',
    body: JSON.stringify({
      username: email,
      password,
    }),
  })
}

// Registration

export function register(user) {
  return request('/users', {
    method: 'POST',
    body: JSON.stringify(user),
  })
}

// Stores and offers

export function getOffers() {
  return request('/offers')
}

export function getStores() {
  return request('/stores')
}

// User profile

export function getUser(id) {
  return request(`/users/${id}`)
}

export function updateUser(id, user) {
  return request(`/users/${id}`, {
    method: 'PUT',
    body: JSON.stringify(user),
  })
}

export function deleteUser(id) {
  return request(`/users/${id}`, {
    method: 'DELETE',
  })
}

// User reservations

export function getUserReservations(id) {
  return request(`/users/${id}/reservations`)
}
export function createReservation(offerId, quantity) {
  return request('/reservations', {
    method: 'POST',
    body: JSON.stringify({ offerId, quantity }),
  })
}

export function getReservation(id) {
  return request(`/reservations/${id}`)
}

export function updateReservationStatus(id, status) {
  return request(`/reservations/${id}`, {
    method: 'PUT',
    body: JSON.stringify({ status }),
  })
}
