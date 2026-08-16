import type { PropsWithChildren } from 'react'
import { Navigate, useLocation } from 'react-router-dom'
import type { Rol } from '../api/types'
import { useAuth } from './AuthContext'

interface Props extends PropsWithChildren {
  roles?: Rol[]
}

export function ProtectedRoute({ children, roles }: Props) {
  const { session } = useAuth()
  const location = useLocation()

  if (!session) return <Navigate to="/login" replace state={{ from: location }} />
  if (roles && !roles.includes(session.rol)) return <Navigate to="/acceso-denegado" replace />
  return children
}
