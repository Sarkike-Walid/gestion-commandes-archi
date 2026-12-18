import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import PrivateRoute from './components/PrivateRoute'
import Navbar from './components/Navbar'
import LoginPage from './pages/LoginPage'
import ClientsPage from './pages/ClientsPage'
import ProduitsPage from './pages/ProduitsPage'
import CommandesPage from './pages/CommandesPage'
import CommandeDetailPage from './pages/CommandeDetailPage'

function ProtectedLayout({ children }) {
  return (
    <PrivateRoute>
      <Navbar />
      <main className="container">{children}</main>
    </PrivateRoute>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/clients" element={<ProtectedLayout><ClientsPage /></ProtectedLayout>} />
        <Route path="/produits" element={<ProtectedLayout><ProduitsPage /></ProtectedLayout>} />
        <Route path="/commandes" element={<ProtectedLayout><CommandesPage /></ProtectedLayout>} />
        <Route path="/commandes/:id" element={<ProtectedLayout><CommandeDetailPage /></ProtectedLayout>} />
        <Route path="*" element={<Navigate to="/commandes" replace />} />
      </Routes>
    </BrowserRouter>
  )
}
