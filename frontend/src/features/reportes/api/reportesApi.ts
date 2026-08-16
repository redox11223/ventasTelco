import { apiClient } from '../../../api/client'
import type { ResumenVentas } from '../types'

export async function obtenerResumen(desde: string, hasta: string) {
  const { data } = await apiClient.get<ResumenVentas>('/reportes/resumen', { params: { desde, hasta } })
  return data
}
