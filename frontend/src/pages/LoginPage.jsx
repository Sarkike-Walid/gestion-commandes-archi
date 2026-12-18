import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { authService } from '../services/authService'

export default function LoginPage() {
  const [isRegister, setIsRegister] = useState(false)
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [role, setRole] = useState('GESTIONNAIRE')
  const [error, setError] = useState('')
  const navigate = useNavigate()

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      if (isRegister) {
        await authService.register(username, password, role)
      } else {
        await authService.login(username, password)
      }
      navigate('/commandes')
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur d\'authentification')
    }
  }

  return (
    <div className="login-wrapper">
      <div className="card">
        <h2>{isRegister ? 'Inscription' : 'Connexion'}</h2>
        {error && <div className="alert-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div style={{ marginBottom: 12 }}>
            <input
              type="text"
              placeholder="Nom d'utilisateur"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
            />
          </div>
          <div style={{ marginBottom: 12 }}>
            <input
              type="password"
              placeholder="Mot de passe"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>
          {isRegister && (
            <div style={{ marginBottom: 12 }}>
              <select value={role} onChange={(e) => setRole(e.target.value)}>
                <option value="GESTIONNAIRE">GESTIONNAIRE</option>
                <option value="ADMIN">ADMIN</option>
              </select>
            </div>
          )}
          <button type="submit" style={{ width: '100%' }}>
            {isRegister ? 'Créer le compte' : 'Se connecter'}
          </button>
        </form>
        <p style={{ marginTop: 14, textAlign: 'center', fontSize: '0.9rem' }}>
          {isRegister ? 'Déjà un compte ?' : 'Pas encore de compte ?'}{' '}
          <a
            href="#toggle"
            onClick={(e) => {
              e.preventDefault()
              setIsRegister(!isRegister)
              setError('')
            }}
          >
            {isRegister ? 'Se connecter' : 'S\'inscrire'}
          </a>
        </p>
      </div>
    </div>
  )
}
