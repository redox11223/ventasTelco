import type { EstadoVenta } from '../../api/types'

export interface VentaDia {
  count: number
  monto: number
}

export interface ResumenVentas {
  desde: string
  hasta: string
  conteosPorEstado: Record<EstadoVenta, number>
  montoTotalAprobadas: number
  ventasPorDia: Record<string, VentaDia>
}
