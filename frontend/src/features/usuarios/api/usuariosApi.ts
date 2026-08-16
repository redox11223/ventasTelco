import { apiClient } from '../../../api/client'
import type { AgenteEquipo } from '../types'

export async function obtenerAgentesEquipo() {
  const { data } = await apiClient.get<AgenteEquipo[]>('/usuarios/equipo')
  return data
}
