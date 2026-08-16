import CheckCircleOutlineIcon from '@mui/icons-material/CheckCircleOutlineOutlined'
import CancelOutlinedIcon from '@mui/icons-material/CancelOutlined'
import { Alert, Button, Dialog, DialogActions, DialogContent, DialogContentText, DialogTitle, IconButton, Snackbar, TextField, Tooltip, Typography } from '@mui/material'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { getErrorMessage } from '../../../shared/utils/errors'
import { aprobarVenta, obtenerPendientes, rechazarVenta } from '../api/ventasApi'
import { VentaDetalleDialog } from '../components/VentaDetalleDialog'
import { VentasTable } from '../components/VentasTable'
import type { Venta } from '../types'

type Action = { type: 'aprobar' | 'rechazar'; venta: Venta } | null

export function PendientesPage() {
  const [pageNumber, setPageNumber] = useState(0)
  const [selected, setSelected] = useState<Venta | null>(null)
  const [action, setAction] = useState<Action>(null)
  const [motivo, setMotivo] = useState('')
  const [success, setSuccess] = useState('')
  const queryClient = useQueryClient()
  const query = useQuery({ queryKey: ['pendientes', pageNumber], queryFn: () => obtenerPendientes({ page: pageNumber, size: 20, sort: 'fechaRegistro,asc' }) })
  const mutation = useMutation({
    mutationFn: () => {
      if (!action) return Promise.reject(new Error('Acción inválida'))
      return action.type === 'aprobar' ? aprobarVenta(action.venta.id) : rechazarVenta(action.venta.id, motivo.trim())
    },
    onSuccess: (_, __, ___, context) => {
      setSuccess(action?.type === 'aprobar' ? 'Venta aprobada correctamente' : 'Venta rechazada correctamente')
      setAction(null); setMotivo(''); queryClient.invalidateQueries({ queryKey: ['pendientes'] })
      return context
    },
  })

  const closeAction = () => { if (!mutation.isPending) { setAction(null); setMotivo(''); mutation.reset() } }

  return <>
    <Typography variant="h4" gutterBottom>Ventas pendientes</Typography>
    <Typography color="text.secondary" sx={{ mb: 3 }}>Revisa la información antes de aprobar o rechazar cada operación.</Typography>
    <VentasTable page={query.data} loading={query.isLoading} error={query.error ? getErrorMessage(query.error) : undefined}
      pageNumber={pageNumber} onPageChange={setPageNumber} onView={setSelected}
      actions={(venta) => <>
        <Tooltip title="Aprobar"><IconButton color="success" size="small" onClick={() => setAction({ type: 'aprobar', venta })}><CheckCircleOutlineIcon fontSize="small" /></IconButton></Tooltip>
        <Tooltip title="Rechazar"><IconButton color="error" size="small" onClick={() => setAction({ type: 'rechazar', venta })}><CancelOutlinedIcon fontSize="small" /></IconButton></Tooltip>
      </>} />
    <VentaDetalleDialog venta={selected} onClose={() => setSelected(null)} />
    <Dialog open={Boolean(action)} onClose={closeAction} fullWidth maxWidth="sm">
      <DialogTitle>{action?.type === 'aprobar' ? 'Aprobar venta' : 'Rechazar venta'}</DialogTitle>
      <DialogContent>
        <DialogContentText sx={{ mb: 2 }}>Venta #{action?.venta.id} de {action?.venta.nombreCliente}.</DialogContentText>
        {mutation.isError && <Alert severity="error" sx={{ mb: 2 }}>{getErrorMessage(mutation.error)}</Alert>}
        {action?.type === 'rechazar' && <TextField autoFocus fullWidth multiline minRows={3} label="Motivo de rechazo"
          value={motivo} onChange={(event) => setMotivo(event.target.value)} error={motivo.length > 255}
          helperText={`${motivo.length}/255 caracteres`} />}
      </DialogContent>
      <DialogActions><Button onClick={closeAction}>Cancelar</Button><Button variant="contained"
        color={action?.type === 'aprobar' ? 'success' : 'error'} disabled={mutation.isPending || (action?.type === 'rechazar' && (!motivo.trim() || motivo.length > 255))}
        onClick={() => mutation.mutate()}>{action?.type === 'aprobar' ? 'Confirmar aprobación' : 'Confirmar rechazo'}</Button></DialogActions>
    </Dialog>
    <Snackbar open={Boolean(success)} autoHideDuration={4000} onClose={() => setSuccess('')} message={success} />
  </>
}
