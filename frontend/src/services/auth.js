
import { ref, computed } from 'vue'
import { jwtDecode } from 'jwt-decode'

const token = ref(sessionStorage.getItem('token'))

export const currentUser = computed(() => {
  if (!token.value) return null

  try {
    const decoded = jwtDecode(token.value)

    if (!decoded.exp || decoded.exp * 1000 <= Date.now()) {
      return null
    }

    return {
      id: decoded.sub,
      email: decoded.username,
      role: decoded.role,
    }
  } catch {
    return null
  }
})

export const isAuthenticated = computed(() => !!currentUser.value)

export const isAdmin = computed(
  () => currentUser.value?.role === 'ROLE_ADMIN',
)

export const isUser = computed(
  () => currentUser.value?.role === 'ROLE_USER',
)

export function setToken(newToken) {
  sessionStorage.setItem('token', newToken)
  token.value = newToken
}

export function logout() {
  sessionStorage.removeItem('token')
  token.value = null
}
