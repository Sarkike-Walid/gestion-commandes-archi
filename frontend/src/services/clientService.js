import api from '../api/axiosConfig'

export const clientService = {
  getAll: () => api.get('/clients').then((r) => r.data),
  getById: (id) => api.get(`/clients/${id}`).then((r) => r.data),
  create: (client) => api.post('/clients', client).then((r) => r.data),
  update: (id, client) => api.put(`/clients/${id}`, client).then((r) => r.data),
  remove: (id) => api.delete(`/clients/${id}`)
}
