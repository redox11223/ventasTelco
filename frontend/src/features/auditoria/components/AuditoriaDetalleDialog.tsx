import { Button, Dialog, DialogActions, DialogContent, DialogTitle, Divider, Stack, Typography } from '@mui/material'
import { EstadoChip } from '../../ventas/components/EstadoChip'
import { formatDateTime } from '../../../shared/utils/format'
import type { AuditoriaVenta } from '../types'

const Detail = ({ label, value }: { label: string; value: React.ReactNode }) => (
  <Stack direction={{ xs: 'column', sm: 'row' }} spacing={0.5} sx={{ justifyContent: 'space-between' }}>
    <Typography variant="body2" color="text.secondary">{label}</Typography>
    <Typography variant="body2" sx={{ fontWeight: 600, textAlign: { sm: 'right' } }}>{value ?? '—'}</Typography>
  </Stack>
)

interface Props {
  auditoria: AuditoriaVenta | null
  onClose: () => void
}

export function AuditoriaDetalleDialog({ auditoria, onClose }: Props) {
  return <Dialog open={Boolean(auditoria)} onClose={onClose} fullWidth maxWidth="sm">
    <DialogTitle>Detalle de auditoría #{auditoria?.id}</DialogTitle>
    {auditoria && <DialogContent dividers>
      <Stack spacing={1.5}>
        <Detail label="Fecha de decisión" value={formatDateTime(auditoria.fecha)} />
        <Detail label="Operador backoffice" value={auditoria.usuarioUsername} />
        <Divider />
        <Detail label="Venta" value={`#${auditoria.ventaId}`} />
        <Detail label="Código de llamada" value={auditoria.codigoLlamada} />
        <Detail label="Cliente" value={auditoria.nombreCliente} />
        <Detail label="Agente" value={auditoria.agenteUsername} />
        <Divider />
        <Detail label="Estado anterior" value={<EstadoChip estado={auditoria.estadoAnterior} />} />
        <Detail label="Estado nuevo" value={<EstadoChip estado={auditoria.estadoNuevo} />} />
        <Detail label="Motivo" value={auditoria.motivo || 'No aplica'} />
      </Stack>
    </DialogContent>}
    <DialogActions><Button onClick={onClose}>Cerrar</Button></DialogActions>
  </Dialog>
}
