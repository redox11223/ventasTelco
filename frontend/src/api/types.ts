export type Rol = 'ADMIN' | 'AGENTE' | 'BACKOFFICE' | 'SUPERVISOR'
export type EstadoVenta = 'PENDIENTE' | 'APROBADA' | 'RECHAZADA'

export interface ErrorResponse {
  timestamp: string
  path: string
  error: string
  message: string
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
  first: boolean
  last: boolean
  empty: boolean
}
