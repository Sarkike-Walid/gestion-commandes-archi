import { NavLink, useNavigate } from 'react-router-dom'
import { authService } from '../services/authService'

export default function Navbar() {
  const navigate = useNavigate()
  const user = authService.getUser()

  const handleLogout = () => {
    authService.logout()
    navigate('/login')
  }

  return (
    <nav className="navbar">
      <NavLink to="/commandes" className="navbar-brand">
        Gestion Commandes ENSA
      </NavLink>
      <div className="navbar-links">
        <NavLink to="/clients">Clients</NavLink>
        <NavLink to="/produits">Produits</NavLink>
        <NavLink to="/commandes">Commandes</NavLink>
        {user && (
          <span style={{ color: '#94a3b8', fontSize: '0.85rem' }}>
            {user.username} ({user.role})
          </span>
        )}
        <button className="btn-secondary btn-sm" onClick={handleLogout}>
          Déconnexion
        </button>
      </div>
    </nav>
  )
}
