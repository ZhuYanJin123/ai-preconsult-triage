import { reactive } from 'vue'

const storedUser = localStorage.getItem('triage_user')

export const auth = reactive({
  token: localStorage.getItem('triage_token') || '',
  user: storedUser ? JSON.parse(storedUser) : null
})

export function setAuth(data) {
  auth.token = data.token
  auth.user = data.user
  localStorage.setItem('triage_token', data.token)
  localStorage.setItem('triage_user', JSON.stringify(data.user))
}

export function clearAuth() {
  auth.token = ''
  auth.user = null
  localStorage.removeItem('triage_token')
  localStorage.removeItem('triage_user')
}

export function roleHome(role) {
  if (role === 'ADMIN') return '/admin/dashboard'
  if (role === 'DOCTOR') return '/doctor/list'
  return '/patient/home'
}
