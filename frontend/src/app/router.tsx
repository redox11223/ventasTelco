import { Navigate, Route, Routes } from 'react-router-dom'
import { LoginPage } from '../auth/LoginPage'
import { ProtectedRoute } from '../auth/ProtectedRoute'
import { useAuth } from '../auth/AuthContext'
import { roleHome } from '../auth/roleHome'
import { AdminPage } from '../features/admin/AdminPage'
import { MisVentasPage } from '../features/ventas/pages/MisVentasPage'
import { NuevaVentaPage } from '../features/ventas/pages/NuevaVentaPage'
import { PendientesPage } from '../features/ventas/pages/PendientesPage'
import { AppLayout } from '../layouts/AppLayout'
import { AccessDeniedPage } from '../shared/pages/AccessDeniedPage'
import { NotFoundPage } from '../shared/pages/NotFoundPage'

function HomeRedirect() {
  const { session } = useAuth()
  return <Navigate to={session ? roleHome[session.rol] : '/login'} replace />
}

const Placeholder = ({ title }: { title: string }) => <h1>{title}</h1>

export function AppRouter() {
  return <Routes>
    <Route path="/login" element={<LoginPage />} />
    <Route element={<ProtectedRoute><AppLayout /></ProtectedRoute>}>
      <Route path="/" element={<HomeRedirect />} />
      <Route path="/acceso-denegado" element={<AccessDeniedPage />} />
      <Route path="/admin" element={<ProtectedRoute roles={['ADMIN']}><AdminPage /></ProtectedRoute>} />
      <Route path="/agente/mis-ventas" element={<ProtectedRoute roles={['AGENTE']}><MisVentasPage /></ProtectedRoute>} />
      <Route path="/agente/nueva-venta" element={<ProtectedRoute roles={['AGENTE']}><NuevaVentaPage /></ProtectedRoute>} />
      <Route path="/backoffice/pendientes" element={<ProtectedRoute roles={['BACKOFFICE']}><PendientesPage /></ProtectedRoute>} />
      <Route path="/supervisor/equipo" element={<ProtectedRoute roles={['SUPERVISOR']}><Placeholder title="Ventas del equipo" /></ProtectedRoute>} />
      <Route path="/supervisor/resumen" element={<ProtectedRoute roles={['SUPERVISOR']}><Placeholder title="Resumen" /></ProtectedRoute>} />
    </Route>
    <Route path="*" element={<NotFoundPage />} />
  </Routes>
}
