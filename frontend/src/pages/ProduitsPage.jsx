import { useEffect, useState } from 'react'
import { produitService } from '../services/produitService'
import Table from '../components/Table'

const EMPTY_FORM = { nom: '', description: '', prix: '', stock: '' }

export default function ProduitsPage() {
  const [produits, setProduits] = useState([])
  const [form, setForm] = useState(EMPTY_FORM)
  const [editingId, setEditingId] = useState(null)
  const [error, setError] = useState('')

  const loadProduits = async () => {
    try {
      setProduits(await produitService.getAll())
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors du chargement des produits')
    }
  }

  useEffect(() => { loadProduits() }, [])

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    const payload = {
      nom: form.nom,
      description: form.description,
      prix: parseFloat(form.prix),
      stock: parseInt(form.stock, 10)
    }
    try {
      if (editingId) {
        await produitService.update(editingId, payload)
      } else {
        await produitService.create(payload)
      }
      setForm(EMPTY_FORM)
      setEditingId(null)
      loadProduits()
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors de l\'enregistrement')
    }
  }

  const handleEdit = (p) => {
    setEditingId(p.id)
    setForm({ nom: p.nom, description: p.description || '', prix: p.prix, stock: p.stock })
  }

  const handleDelete = async (id) => {
    setError('')
    try {
      await produitService.remove(id)
      loadProduits()
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors de la suppression')
    }
  }

  const columns = [
    { key: 'id', label: 'ID' },
    { key: 'nom', label: 'Nom' },
    { key: 'description', label: 'Description' },
    { key: 'prix', label: 'Prix (DH)', render: (p) => `${Number(p.prix).toFixed(2)} DH` },
    { key: 'stock', label: 'Stock' },
    {
      key: 'actions',
      label: 'Actions',
      render: (p) => (
        <>
          <button className="btn-secondary btn-sm" onClick={() => handleEdit(p)}>Modifier</button>
          <button className="btn-danger btn-sm" onClick={() => handleDelete(p.id)}>Supprimer</button>
        </>
      )
    }
  ]

  return (
    <>
      <div className="card">
        <h2>{editingId ? `Modifier le produit #${editingId}` : 'Ajouter un produit'}</h2>
        {error && <div className="alert-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <input placeholder="Nom" value={form.nom} onChange={(e) => setForm({ ...form, nom: e.target.value })} required />
            <input placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
            <input type="number" step="0.01" min="0.01" placeholder="Prix" value={form.prix} onChange={(e) => setForm({ ...form, prix: e.target.value })} required />
            <input type="number" min="0" placeholder="Stock" value={form.stock} onChange={(e) => setForm({ ...form, stock: e.target.value })} required />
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
        <h2>Catalogue des produits</h2>
        <Table columns={columns} data={produits} emptyMessage="Aucun produit enregistré." />
      </div>
    </>
  )
}
