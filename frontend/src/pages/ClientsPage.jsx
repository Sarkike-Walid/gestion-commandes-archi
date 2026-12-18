import { useEffect, useState } from 'react'
import { clientService } from '../services/clientService'
import Table from '../components/Table'

const EMPTY_FORM = { nom: '', prenom: '', email: '', telephone: '', adresse: '' }

export default function ClientsPage() {
  const [clients, setClients] = useState([])
  const [form, setForm] = useState(EMPTY_FORM)
  const [editingId, setEditingId] = useState(null)
  const [error, setError] = useState('')

  const loadClients = async () => {
    try {
      setClients(await clientService.getAll())
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors du chargement des clients')
    }
  }

  useEffect(() => { loadClients() }, [])

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      if (editingId) {
        await clientService.update(editingId, form)
      } else {
        await clientService.create(form)
      }
      setForm(EMPTY_FORM)
      setEditingId(null)
      loadClients()
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors de l\'enregistrement')
    }
  }

  const handleEdit = (client) => {
    setEditingId(client.id)
    setForm({
      nom: client.nom,
      prenom: client.prenom,
      email: client.email,
      telephone: client.telephone,
      adresse: client.adresse
    })
  }

  const handleDelete = async (id) => {
    setError('')
    try {
      await clientService.remove(id)
      loadClients()
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors de la suppression')
    }
  }

  const columns = [
    { key: 'id', label: 'ID' },
    { key: 'nom', label: 'Nom' },
    { key: 'prenom', label: 'Prénom' },
    { key: 'email', label: 'Email' },
    { key: 'telephone', label: 'Téléphone' },
    { key: 'adresse', label: 'Adresse' },
    {
      key: 'actions',
      label: 'Actions',
      render: (c) => (
        <>
          <button className="btn-secondary btn-sm" onClick={() => handleEdit(c)}>Modifier</button>
          <button className="btn-danger btn-sm" onClick={() => handleDelete(c.id)}>Supprimer</button>
        </>
      )
    }
  ]

  return (
    <>
      <div className="card">
        <h2>{editingId ? `Modifier le client #${editingId}` : 'Ajouter un client'}</h2>
        {error && <div className="alert-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <input placeholder="Nom" value={form.nom} onChange={(e) => setForm({ ...form, nom: e.target.value })} required />
            <input placeholder="Prénom" value={form.prenom} onChange={(e) => setForm({ ...form, prenom: e.target.value })} required />
            <input type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
            <input placeholder="Téléphone" value={form.telephone} onChange={(e) => setForm({ ...form, telephone: e.target.value })} required />
            <input placeholder="Adresse" value={form.adresse} onChange={(e) => setForm({ ...form, adresse: e.target.value })} required />
          </div>
          <button type="submit">{editingId ? 'Mettre à jour' : 'Créer'}</button>
          {editingId && (
            <button
              type="button"
              className="btn-secondary"
              style={{ marginLeft: 8 }}
              onClick={() => { setEditingId(null); setForm(EMPTY_FORM) }}
            >
              Annuler
            </button>
          )}
        </form>
      </div>

      <div className="card">
        <h2>Liste des clients</h2>
        <Table columns={columns} data={clients} emptyMessage="Aucun client enregistré." />
      </div>
    </>
  )
}
