import { apiClient } from '../../../api/client'
import type { PageResponse } from '../../../api/types'
import type { CrearVentaPayload, Venta, VentaFilters } from '../types'

interface PageParams extends VentaFilters {
  page: number
  size: number
  sort?: string
}

function cleanParams(params: PageParams) {
  return Object.fromEntries(Object.entries(params).filter(([, value]) => value !== '' && value !== undefined))
}

export async function crearVenta(payload: CrearVentaPayload) {
  const { data } = await apiClient.post<Venta>('/ventas', payload)
  return data
}

export async function obtenerMisVentas(params: PageParams) {
  const { data } = await apiClient.get<PageResponse<Venta>>('/ventas/mis-ventas', { params: cleanParams(params) })
  return data
}

export async function obtenerPendientes(params: Pick<PageParams, 'page' | 'size' | 'sort'>) {
  const { data } = await apiClient.get<PageResponse<Venta>>('/ventas/pendientes', { params })
  return data
}

export async function obtenerVentasEquipo(params: PageParams) {
  const { data } = await apiClient.get<PageResponse<Venta>>('/ventas/equipo', { params: cleanParams(params) })
  return data
}

export async function aprobarVenta(id: number) {
  const { data } = await apiClient.post<Venta>(`/ventas/${id}/aprobar`)
  return data
}

export async function rechazarVenta(id: number, motivoRechazo: string) {
  const { data } = await apiClient.post<Venta>(`/ventas/${id}/rechazar`, { motivoRechazo })
  return data
}
