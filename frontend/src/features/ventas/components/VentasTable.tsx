import VisibilityOutlinedIcon from '@mui/icons-material/VisibilityOutlined'
import { Alert, Box, CircularProgress, IconButton, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TablePagination, TableRow, Tooltip, Typography } from '@mui/material'
import type { PageResponse } from '../../../api/types'
import { formatCurrency, formatDateTime } from '../../../shared/utils/format'
import type { Venta } from '../types'
import { EstadoChip } from './EstadoChip'

interface Props {
  page?: PageResponse<Venta>
  loading: boolean
  error?: string
  pageNumber: number
  onPageChange: (page: number) => void
  onView: (venta: Venta) => void
  actions?: (venta: Venta) => React.ReactNode
}

export function VentasTable({ page, loading, error, pageNumber, onPageChange, onView, actions }: Props) {
  if (loading) return <Box sx={{ minHeight: 240, display: 'grid', placeItems: 'center' }}><CircularProgress /></Box>
  if (error) return <Alert severity="error">{error}</Alert>
  if (!page?.content.length) return <Paper variant="outlined" sx={{ p: 5, textAlign: 'center' }}>
    <Typography color="text.secondary">No se encontraron ventas para los criterios seleccionados.</Typography>
  </Paper>

  return <Paper variant="outlined">
    <TableContainer>
      <Table size="small">
        <TableHead><TableRow>
          <TableCell>ID</TableCell><TableCell>Cliente</TableCell><TableCell>Agente</TableCell>
          <TableCell>Plan nuevo</TableCell><TableCell>Monto</TableCell><TableCell>Estado</TableCell>
          <TableCell>Registro</TableCell><TableCell align="right">Acciones</TableCell>
        </TableRow></TableHead>
        <TableBody>{page.content.map((venta) => <TableRow hover key={venta.id}>
          <TableCell>{venta.id}</TableCell>
          <TableCell><Typography variant="body2" sx={{ fontWeight: 600 }}>{venta.nombreCliente}</Typography><Typography variant="caption" color="text.secondary">{venta.dniCliente}</Typography></TableCell>
          <TableCell>{venta.agenteUsername}</TableCell><TableCell>{venta.planNuevo}</TableCell>
          <TableCell>{formatCurrency(venta.monto)}</TableCell><TableCell><EstadoChip estado={venta.estado} /></TableCell>
          <TableCell>{formatDateTime(venta.fechaRegistro)}</TableCell>
          <TableCell align="right">
            <Tooltip title="Ver detalle"><IconButton size="small" onClick={() => onView(venta)}><VisibilityOutlinedIcon fontSize="small" /></IconButton></Tooltip>
            {actions?.(venta)}
          </TableCell>
        </TableRow>)}</TableBody>
      </Table>
    </TableContainer>
    <TablePagination component="div" count={page.totalElements} page={pageNumber} rowsPerPage={page.size}
      onPageChange={(_, next) => onPageChange(next)} rowsPerPageOptions={[page.size]} labelDisplayedRows={({ from, to, count }) => `${from}–${to} de ${count}`} />
  </Paper>
}
