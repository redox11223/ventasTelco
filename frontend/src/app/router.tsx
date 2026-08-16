import { Box, CircularProgress } from '@mui/material'
import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import { LoginPage } from '../auth/LoginPage'
import { ProtectedRoute } from '../auth/ProtectedRoute'
import { useAuth } from '../auth/AuthContext'
import { roleHome } from '../auth/roleHome'
import { AppLayout } from '../layouts/AppLayout'
import { AccessDeniedPage } from '../shared/pages/AccessDeniedPage'
import { NotFoundPage } from '../shared/pages/NotFoundPage'

const AuditoriaPage = lazy(() => import('../features/auditoria/pages/AuditoriaPage').then((module) => ({ default: module.AuditoriaPage })))
const MisVentasPage = lazy(() => import('../features/ventas/pages/MisVentasPage').then((module) => ({ default: module.MisVentasPage })))
const NuevaVentaPage = lazy(() => import('../features/ventas/pages/NuevaVentaPage').then((module) => ({ default: module.NuevaVentaPage })))
const PendientesPage = lazy(() => import('../features/ventas/pages/PendientesPage').then((module) => ({ default: module.PendientesPage })))
const VentasEquipoPage = lazy(() => import('../features/ventas/pages/VentasEquipoPage').then((module) => ({ default: module.VentasEquipoPage })))
const ResumenPage = lazy(() => import('../features/reportes/pages/ResumenPage').then((module) => ({ default: module.ResumenPage })))

function HomeRedirect() {
  const { session } = useAuth()
  return <Navigate to={session ? roleHome[session.rol] : '/login'} replace />
}

export function AppRouter() {
  return <Suspense fallback={<Box sx={{ minHeight: 320, display: 'grid', placeItems: 'center' }}><CircularProgress /></Box>}><Routes>
    <Route path="/login" element={<LoginPage />} />
    <Route element={<ProtectedRoute><AppLayout /></ProtectedRoute>}>
      <Route path="/" element={<HomeRedirect />} />
      <Route path="/acceso-denegado" element={<AccessDeniedPage />} />
      <Route path="/admin" element={<ProtectedRoute roles={['ADMIN']}><Navigate to="/admin/auditoria" replace /></ProtectedRoute>} />
      <Route path="/admin/auditoria" element={<ProtectedRoute roles={['ADMIN']}><AuditoriaPage /></ProtectedRoute>} />
      <Route path="/agente/mis-ventas" element={<ProtectedRoute roles={['AGENTE']}><MisVentasPage /></ProtectedRoute>} />
      <Route path="/agente/nueva-venta" element={<ProtectedRoute roles={['AGENTE']}><NuevaVentaPage /></ProtectedRoute>} />
      <Route path="/backoffice/pendientes" element={<ProtectedRoute roles={['BACKOFFICE']}><PendientesPage /></ProtectedRoute>} />
      <Route path="/supervisor/equipo" element={<ProtectedRoute roles={['SUPERVISOR']}><VentasEquipoPage /></ProtectedRoute>} />
      <Route path="/supervisor/resumen" element={<ProtectedRoute roles={['SUPERVISOR']}><ResumenPage /></ProtectedRoute>} />
    </Route>
    <Route path="*" element={<NotFoundPage />} />
  </Routes></Suspense>
}
