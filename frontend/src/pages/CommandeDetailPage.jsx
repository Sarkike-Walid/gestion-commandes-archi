import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { commandeService } from '../services/commandeService'
import { produitService } from '../services/produitService'
import Table from '../components/Table'

const TRANSITIONS = {
  EN_ATTENTE: ['VALIDEE', 'ANNULEE'],
  VALIDEE: ['EXPEDIEE', 'ANNULEE'],
  EXPEDIEE: ['LIVREE'],
  LIVREE: [],
  ANNULEE: []
}

export default function CommandeDetailPage() {
  const { id } = useParams()
  const [commande, setCommande] = useState(null)
  const [produits, setProduits] = useState([])
  const [produitId, setProduitId] = useState('')
  const [quantite, setQuantite] = useState(1)
  const [error, setError] = useState('')

  const loadData = async () => {
    try {
      const [cmd, prods] = await Promise.all([
        commandeService.getById(id),
        produitService.getAll()
      ])
      setCommande(cmd)
      setProduits(prods)
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors du chargement de la commande')
    }
  }

  useEffect(() => { loadData() }, [id])

  const handleAddLigne = async (e) => {
    e.preventDefault()
    setError('')
    try {
      const updated = await commandeService.ajouterLigne(id, Number(produitId), Number(quantite))
      setCommande(updated)
      setProduitId('')
      setQuantite(1)
    } catch (err) {
      setError(err.response?.data?.message || 'Impossible d\'ajouter l\'article')
    }
  }

  const handleDeleteLigne = async (ligneId) => {
    setError('')
    try {
      const updated = await commandeService.supprimerLigne(id, ligneId)
      setCommande(updated)
    } catch (err) {
      setError(err.response?.data?.message || 'Impossible de supprimer la ligne')
    }
  }

  const handleStatutChange = async (nouveauStatut) => {
    setError('')
    try {
      const updated = await commandeService.updateStatut(id, nouveauStatut)
      setCommande(updated)
    } catch (err) {
      setError(err.response?.data?.message || 'Transition de statut impossible')
    }
  }

  const getProduitNom = (pid) => {
    const p = produits.find((item) => item.id === pid)
    return p ? p.nom : `Produit #${pid}`
  }

  if (!commande) {
    return <div className="card">{error ? <div className="alert-error">{error}</div> : 'Chargement...'}</div>
  }

  const isModifiable = commande.statut === 'EN_ATTENTE'
  const nextStatuts = TRANSITIONS[commande.statut] || []

  const columns = [
    { key: 'id', label: 'Ligne ID' },
    { key: 'produitId', label: 'Produit', render: (l) => getProduitNom(l.produitId) },
    { key: 'quantite', label: 'Quantité' },
    { key: 'prixUnitaire', label: 'Prix Unitaire', render: (l) => `${Number(l.prixUnitaire).toFixed(2)} DH` },
    { key: 'sousTotal', label: 'Sous-total', render: (l) => `${Number(l.sousTotal).toFixed(2)} DH` },
    {
      key: 'actions',
      label: 'Actions',
      render: (l) =>
        isModifiable ? (
          <button className="btn-danger btn-sm" onClick={() => handleDeleteLigne(l.id)}>
            Retirer
          </button>
        ) : (
          <span style={{ color: '#64748b', fontSize: '0.85rem' }}>Verrouillée</span>
        )
    }
  ]

  return (
    <>
      <div style={{ marginBottom: 14 }}>
        <Link to="/commandes" className="btn btn-secondary btn-sm">← Retour aux commandes</Link>
      </div>

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
          <div>
            <h2>Commande #{commande.id}</h2>
            <p>Client ID : {commande.clientId} — Date : {new Date(commande.dateCommande).toLocaleString('fr-FR')}</p>
          </div>
          <div style={{ textAlign: 'right' }}>
            <span className={`badge badge-${commande.statut}`} style={{ fontSize: '0.95rem' }}>
              {commande.statut}
            </span>
            <h3 style={{ marginTop: 8, marginBottom: 0 }}>
              Total : {Number(commande.montantTotal).toFixed(2)} DH
            </h3>
          </div>
        </div>

        {error && <div className="alert-error" style={{ marginTop: 14 }}>{error}</div>}

        {nextStatuts.length > 0 && (
          <div style={{ marginTop: 16, display: 'flex', gap: 10 }}>
            {nextStatuts.map((st) => (
              <button
                key={st}
                className={st === 'ANNULEE' ? 'btn-danger' : 'btn-success'}
                onClick={() => handleStatutChange(st)}
              >
                Passer à {st}
              </button>
            ))}
          </div>
        )}
      </div>

      {isModifiable && (
        <div className="card">
          <h3>Ajouter un article</h3>
          <form onSubmit={handleAddLigne} style={{ display: 'flex', gap: 12, alignItems: 'center' }}>
            <select value={produitId} onChange={(e) => setProduitId(e.target.value)} required>
              <option value="">-- Sélectionner un produit --</option>
              {produits.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.nom} — {Number(p.prix).toFixed(2)} DH (Stock : {p.stock})
                </option>
              ))}
            </select>
            <input
              type="number"
              min="1"
              style={{ width: 120 }}
              value={quantite}
              onChange={(e) => setQuantite(e.target.value)}
              required
            />
            <button type="submit" style={{ whiteSpace: 'nowrap' }}>Ajouter</button>
          </form>
        </div>
      )}

      <div className="card">
        <h3>Articles de la commande</h3>
        <Table columns={columns} data={commande.lignes} emptyMessage="Aucun article dans cette commande." />
      </div>
    </>
  )
}
