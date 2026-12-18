import api from '../api/axiosConfig'

export const authService = {
  async login(username, password) {
    const { data } = await api.post('/auth/login', { username, password })
    localStorage.setItem('jwt_token', data.token)
    localStorage.setItem('auth_user', JSON.stringify({ username: data.username, role: data.role }))
    return data
  },

  async register(username, password, role = 'GESTIONNAIRE') {
    const { data } = await api.post('/auth/register', { username, password, role })
    localStorage.setItem('jwt_token', data.token)
    localStorage.setItem('auth_user', JSON.stringify({ username: data.username, role: data.role }))
    return data
  },

  logout() {
    localStorage.removeItem('jwt_token')
    localStorage.removeItem('auth_user')
  },

  isAuthenticated() {
    return Boolean(localStorage.getItem('jwt_token'))
  },

  getUser() {
    const raw = localStorage.getItem('auth_user')
    return raw ? JSON.parse(raw) : null
  }
}
