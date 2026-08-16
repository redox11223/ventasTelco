import { Button, Dialog, DialogActions, DialogContent, DialogTitle, Divider, Stack, Typography } from '@mui/material'
import { formatCurrency, formatDateTime } from '../../../shared/utils/format'
import type { Venta } from '../types'
import { EstadoChip } from './EstadoChip'

const Detail = ({ label, value }: { label: string; value: React.ReactNode }) => (
  <Stack direction={{ xs: 'column', sm: 'row' }} spacing={0.5} sx={{ justifyContent: 'space-between' }}>
    <Typography color="text.secondary" variant="body2">{label}</Typography>
    <Typography variant="body2" sx={{ fontWeight: 600, textAlign: { sm: 'right' } }}>{value || '—'}</Typography>
  </Stack>
)

interface Props { venta: Venta | null; onClose: () => void }

export function VentaDetalleDialog({ venta, onClose }: Props) {
  return <Dialog open={Boolean(venta)} onClose={onClose} fullWidth maxWidth="sm">
    <DialogTitle>Detalle de venta #{venta?.id}</DialogTitle>
    {venta && <DialogContent dividers>
      <Stack spacing={1.5}>
        <Detail label="Estado" value={<EstadoChip estado={venta.estado} />} />
        <Detail label="Agente" value={venta.agenteUsername} />
        <Divider />
        <Detail label="Cliente" value={venta.nombreCliente} />
        <Detail label="DNI / RUC" value={venta.dniCliente} />
        <Detail label="Teléfono" value={venta.telefonoCliente} />
        <Detail label="Dirección" value={venta.direccionCliente} />
        <Divider />
        <Detail label="Plan actual" value={venta.planActual} />
        <Detail label="Plan nuevo" value={venta.planNuevo} />
        <Detail label="Producto" value={venta.producto} />
        <Detail label="Monto" value={formatCurrency(venta.monto)} />
        <Detail label="Código de llamada" value={venta.codigoLlamada} />
        <Detail label="Registrada" value={formatDateTime(venta.fechaRegistro)} />
        <Detail label="Validada" value={formatDateTime(venta.fechaValidacion)} />
        {venta.motivoRechazo && <Detail label="Motivo de rechazo" value={venta.motivoRechazo} />}
      </Stack>
    </DialogContent>}
    <DialogActions><Button onClick={onClose}>Cerrar</Button></DialogActions>
  </Dialog>
}
