import { Chip } from '@mui/material'
import type { EstadoVenta } from '../../../api/types'

const colors: Record<EstadoVenta, 'warning' | 'success' | 'error'> = {
  PENDIENTE: 'warning', APROBADA: 'success', RECHAZADA: 'error',
}

export function EstadoChip({ estado }: { estado: EstadoVenta }) {
  return <Chip label={estado} color={colors[estado]} size="small" variant="outlined" />
}
