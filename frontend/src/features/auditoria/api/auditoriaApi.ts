import { apiClient } from '../../../api/client'
import type { PageResponse } from '../../../api/types'
import type { AuditoriaVenta, FiltrosAuditoria, ResumenAuditoria } from '../types'

function cleanParams(params: Record<string, unknown>) {
  return Object.fromEntries(
    Object.entries(params).filter(([, value]) => value !== '' && value !== undefined),
  )
}

export async function obtenerAuditorias(
  filtros: FiltrosAuditoria,
  page: number,
  size = 20,
) {
  const { data } = await apiClient.get<PageResponse<AuditoriaVenta>>('/auditorias/ventas', {
    params: cleanParams({ ...filtros, page, size, sort: 'fecha,desc' }),
  })
  return data
}

export async function obtenerResumenAuditoria(filtros: FiltrosAuditoria) {
  const { data } = await apiClient.get<ResumenAuditoria>('/auditorias/ventas/resumen', {
    params: cleanParams({ ...filtros }),
  })
  return data
}
