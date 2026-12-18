import api from '../api/axiosConfig'

export const commandeService = {
  getAll: (clientId) =>
    api.get('/commandes', { params: clientId ? { clientId } : {} }).then((r) => r.data),
  getById: (id) => api.get(`/commandes/${id}`).then((r) => r.data),
  create: (clientId) => api.post('/commandes', { clientId }).then((r) => r.data),
  ajouterLigne: (id, produitId, quantite) =>
    api.post(`/commandes/${id}/lignes`, { produitId, quantite }).then((r) => r.data),
  modifierLigne: (id, ligneId, produitId, quantite) =>
    api.put(`/commandes/${id}/lignes/${ligneId}`, { produitId, quantite }).then((r) => r.data),
  supprimerLigne: (id, ligneId) =>
    api.delete(`/commandes/${id}/lignes/${ligneId}`).then((r) => r.data),
  updateStatut: (id, statut) =>
    api.put(`/commandes/${id}/statut`, { statut }).then((r) => r.data),
  remove: (id) => api.delete(`/commandes/${id}`)
}
