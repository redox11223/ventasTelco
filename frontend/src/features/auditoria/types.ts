import type { EstadoVenta } from '../../api/types'

export interface AuditoriaVenta {
  id: number
  ventaId: number
  codigoLlamada: string
  nombreCliente: string
  agenteUsername: string
  estadoAnterior: EstadoVenta
  estadoNuevo: EstadoVenta
  motivo: string | null
  usuarioId: number
  usuarioUsername: string
  fecha: string
}

export interface ResumenAuditoria {
  totalProcesadas: number
  aprobadas: number
  rechazadas: number
  porcentajeAprobacion: number
}

export interface FiltrosAuditoria {
  desde?: string
  hasta?: string
  resultado?: 'APROBADA' | 'RECHAZADA' | ''
  operador?: string
  codigoLlamada?: string
}
