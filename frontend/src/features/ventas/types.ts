import type { EstadoVenta } from '../../api/types'

export type PlanVenta =
  | 'SIN_PLAN'
  | 'INTERNET_50_MBPS'
  | 'INTERNET_100_MBPS'
  | 'INTERNET_150_MBPS'
  | 'INTERNET_200_MBPS'
  | 'INTERNET_300_MBPS'
  | 'INTERNET_400_MBPS'
  | 'INTERNET_500_MBPS'
  | 'INTERNET_600_MBPS'

export interface Venta {
  id: number
  agenteId: number
  agenteUsername: string
  dniCliente: string
  nombreCliente: string
  telefonoCliente: string
  direccionCliente: string
  planActual: string
  planNuevo: string
  codigoLlamada: string
  producto: string
  monto: number
  estado: EstadoVenta
  motivoRechazo: string | null
  fechaRegistro: string
  fechaValidacion: string | null
  createdAt: string
  updatedAt: string
}

export interface CrearVentaPayload {
  dniCliente: string
  nombreCliente: string
  telefonoCliente: string
  direccionCliente: string
  planActual: PlanVenta
  planNuevo: Exclude<PlanVenta, 'SIN_PLAN'>
  monto: number
}

export interface VentaFilters {
  estado?: EstadoVenta | ''
  desde?: string
  hasta?: string
  agenteId?: number | ''
}
