import api from '../api/axiosConfig'

export const produitService = {
  getAll: () => api.get('/produits').then((r) => r.data),
  getById: (id) => api.get(`/produits/${id}`).then((r) => r.data),
  create: (produit) => api.post('/produits', produit).then((r) => r.data),
  update: (id, produit) => api.put(`/produits/${id}`, produit).then((r) => r.data),
  remove: (id) => api.delete(`/produits/${id}`),
  updateStock: (id, quantite) => api.put(`/produits/${id}/stock`, { quantite }).then((r) => r.data)
}
