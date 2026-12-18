import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { commandeService } from '../services/commandeService'
import { clientService } from '../services/clientService'
import Table from '../components/Table'

export default function CommandesPage() {
  const [commandes, setCommandes] = useState([])
  const [clients, setClients] = useState([])
  const [selectedClientId, setSelectedClientId] = useState('')
  const [filterClientId, setFilterClientId] = useState('')
  const [error, setError] = useState('')

  const loadData = async (clientFilter = '') => {
    try {
      const [cmds, cls] = await Promise.all([
        commandeService.getAll(clientFilter || undefined),
        clientService.getAll()
      ])
      setCommandes(cmds)
      setClients(cls)
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors du chargement')
    }
  }

  useEffect(() => { loadData() }, [])

  const handleCreate = async (e) => {
    e.preventDefault()
    if (!selectedClientId) return
    setError('')
    try {
      await commandeService.create(Number(selectedClientId))
      setSelectedClientId('')
      loadData(filterClientId)
    } catch (err) {
      setError(err.response?.data?.message || 'Impossible de créer la commande')
    }
  }

  const handleFilterChange = (val) => {
    setFilterClientId(val)
    loadData(val)
  }

  const handleDelete = async (id) => {
    setError('')
    try {
      await commandeService.remove(id)
      loadData(filterClientId)
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors de la suppression')
    }
  }

  const getClientName = (clientId) => {
    const c = clients.find((item) => item.id === clientId)
    return c ? `${c.prenom} ${c.nom}` : `Client #${clientId}`
  }

  const columns = [
    { key: 'id', label: 'ID' },
    { key: 'clientId', label: 'Client', render: (cmd) => getClientName(cmd.clientId) },
    {
      key: 'dateCommande',
      label: 'Date',
      render: (cmd) => new Date(cmd.dateCommande).toLocaleString('fr-FR')
    },
    {
      key: 'statut',
      label: 'Statut',
      render: (cmd) => <span className={`badge badge-${cmd.statut}`}>{cmd.statut}</span>
    },
    {
      key: 'montantTotal',
      label: 'Montant Total',
      render: (cmd) => `${Number(cmd.montantTotal).toFixed(2)} DH`
    },
    {
      key: 'actions',
      label: 'Actions',
      render: (cmd) => (
        <>
          <Link to={`/commandes/${cmd.id}`} className="btn btn-sm">Détails</Link>
          <button className="btn-danger btn-sm" onClick={() => handleDelete(cmd.id)}>Supprimer</button>
        </>
      )
    }
  ]

  return (
    <>
      <div className="card">
        <h2>Nouvelle commande</h2>
        {error && <div className="alert-error">{error}</div>}
        <form onSubmit={handleCreate} style={{ display: 'flex', gap: 12, alignItems: 'center' }}>
          <select value={selectedClientId} onChange={(e) => setSelectedClientId(e.target.value)} required>
            <option value="">-- Sélectionner un client --</option>
            {clients.map((c) => (
              <option key={c.id} value={c.id}>
                {c.prenom} {c.nom} ({c.email})
              </option>
            ))}
          </select>
          <button type="submit" style={{ whiteSpace: 'nowrap' }}>Créer la commande</button>
        </form>
      </div>

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
          <h2 style={{ marginBottom: 0 }}>Liste des commandes</h2>
          <select
            style={{ width: 250 }}
            value={filterClientId}
            onChange={(e) => handleFilterChange(e.target.value)}
          >
            <option value="">Tous les clients</option>
            {clients.map((c) => (
              <option key={c.id} value={c.id}>
                {c.prenom} {c.nom}
              </option>
            ))}
          </select>
        </div>
        <Table columns={columns} data={commandes} emptyMessage="Aucune commande trouvée." />
      </div>
    </>
  )
}
