import type { Rol } from '../api/types'

export const roleHome: Record<Rol, string> = {
  AGENTE: '/agente/mis-ventas',
  BACKOFFICE: '/backoffice/pendientes',
  SUPERVISOR: '/supervisor/equipo',
  ADMIN: '/admin/auditoria',
}
