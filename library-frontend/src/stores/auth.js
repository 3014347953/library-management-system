import { reactive } from 'vue'

const TOKEN_KEY = 'library_token'
const USER_KEY = 'library_user'

export const authState = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: JSON.parse(localStorage.getItem(USER_KEY) || 'null'),
})

export function setAuth(token, user) {
  authState.token = token
  authState.user = user
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function setUser(user) {
  authState.user = user
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function clearAuth() {
  authState.token = ''
  authState.user = null
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export function getToken() {
  return authState.token
}

export function hasPermission(code) {
  return !!(authState.user && authState.user.permissions && authState.user.permissions.includes(code))
}

export function hasRole(code) {
  return !!(authState.user && authState.user.roles && authState.user.roles.includes(code))
}
