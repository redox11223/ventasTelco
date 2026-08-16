import type { EstadoVenta } from '../../api/types'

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
  planActual: string
  planNuevo: string
  codigoLlamada: string
  producto: string
  monto: number
}

export interface VentaFilters {
  estado?: EstadoVenta | ''
  desde?: string
  hasta?: string
  agenteId?: number | ''
}
