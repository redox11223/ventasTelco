import CheckCircleOutlinedIcon from '@mui/icons-material/CheckCircleOutlined'
import FactCheckOutlinedIcon from '@mui/icons-material/FactCheckOutlined'
import SearchOutlinedIcon from '@mui/icons-material/SearchOutlined'
import TrendingUpOutlinedIcon from '@mui/icons-material/TrendingUpOutlined'
import VisibilityOutlinedIcon from '@mui/icons-material/VisibilityOutlined'
import CancelOutlinedIcon from '@mui/icons-material/CancelOutlined'
import { Alert, Box, Button, Card, CardContent, Chip, CircularProgress, IconButton, MenuItem, Paper, Stack, Table, TableBody, TableCell, TableContainer, TableHead, TablePagination, TableRow, TextField, Tooltip, Typography } from '@mui/material'
import { keepPreviousData, useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { getErrorMessage } from '../../../shared/utils/errors'
import { formatDateTime } from '../../../shared/utils/format'
import { obtenerAuditorias, obtenerResumenAuditoria } from '../api/auditoriaApi'
import { AuditoriaDetalleDialog } from '../components/AuditoriaDetalleDialog'
import type { AuditoriaVenta, FiltrosAuditoria } from '../types'

function localDate(date: Date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function initialFilters(): FiltrosAuditoria {
  const now = new Date()
  return {
    desde: localDate(new Date(now.getFullYear(), now.getMonth(), 1)),
    hasta: localDate(now),
    resultado: '',
    operador: '',
    codigoLlamada: '',
  }
}

export function AuditoriaPage() {
  const [filters, setFilters] = useState<FiltrosAuditoria>(initialFilters)
  const [draft, setDraft] = useState<FiltrosAuditoria>(initialFilters)
  const [pageNumber, setPageNumber] = useState(0)
  const [selected, setSelected] = useState<AuditoriaVenta | null>(null)
  const invalidRange = Boolean(draft.desde && draft.hasta && draft.desde > draft.hasta)

  const audits = useQuery({
    queryKey: ['auditorias', filters, pageNumber],
    queryFn: () => obtenerAuditorias(filters, pageNumber),
    placeholderData: keepPreviousData,
  })
  const summary = useQuery({
    queryKey: ['auditorias-resumen', filters],
    queryFn: () => obtenerResumenAuditoria(filters),
  })

  const applyFilters = () => {
    if (invalidRange) return
    setFilters(draft)
    setPageNumber(0)
  }

  const clearFilters = () => {
    const empty: FiltrosAuditoria = { resultado: '', operador: '', codigoLlamada: '' }
    setDraft(empty)
    setFilters(empty)
    setPageNumber(0)
  }

  return <>
    <Typography variant="h4" gutterBottom>Auditoría de ventas</Typography>
    <Typography color="text.secondary" sx={{ mb: 3 }}>Consulta quién aprobó o rechazó cada venta y cuándo se realizó la decisión.</Typography>

    <Box component="form" onSubmit={(event) => { event.preventDefault(); applyFilters() }}
      sx={{ display: 'flex', gap: 2, flexWrap: 'wrap', mb: 3, alignItems: 'center' }}>
      <TextField size="small" type="date" label="Desde" value={draft.desde ?? ''}
        slotProps={{ inputLabel: { shrink: true } }} onChange={(event) => setDraft({ ...draft, desde: event.target.value })} />
      <TextField size="small" type="date" label="Hasta" value={draft.hasta ?? ''} error={invalidRange}
        helperText={invalidRange ? 'Rango inválido' : undefined} slotProps={{ inputLabel: { shrink: true } }}
        onChange={(event) => setDraft({ ...draft, hasta: event.target.value })} />
      <TextField select size="small" label="Resultado" value={draft.resultado ?? ''} sx={{ minWidth: 160 }}
        onChange={(event) => setDraft({ ...draft, resultado: event.target.value as FiltrosAuditoria['resultado'] })}>
        <MenuItem value="">Todos</MenuItem><MenuItem value="APROBADA">Aprobada</MenuItem><MenuItem value="RECHAZADA">Rechazada</MenuItem>
      </TextField>
      <TextField size="small" label="Operador" value={draft.operador ?? ''} placeholder="back1"
        onChange={(event) => setDraft({ ...draft, operador: event.target.value })} />
      <TextField size="small" label="Código de llamada" value={draft.codigoLlamada ?? ''} placeholder="CALL-001"
        onChange={(event) => setDraft({ ...draft, codigoLlamada: event.target.value })} />
      <Button type="submit" variant="contained" startIcon={<SearchOutlinedIcon />} disabled={invalidRange}>Aplicar</Button>
      <Button onClick={clearFilters}>Limpiar</Button>
    </Box>

    {summary.isLoading && <Box sx={{ height: 120, display: 'grid', placeItems: 'center' }}><CircularProgress /></Box>}
    {summary.isError && <Alert severity="error" sx={{ mb: 3 }}>{getErrorMessage(summary.error, 'No se pudieron cargar los indicadores')}</Alert>}
    {summary.data && <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: 'repeat(2, 1fr)', lg: 'repeat(4, 1fr)' }, gap: 2, mb: 3 }}>
      <MetricCard label="Total procesadas" value={summary.data.totalProcesadas} color="#0b57d0" icon={<FactCheckOutlinedIcon />} />
      <MetricCard label="Aprobadas" value={summary.data.aprobadas} color="#2e7d32" icon={<CheckCircleOutlinedIcon />} />
      <MetricCard label="Rechazadas" value={summary.data.rechazadas} color="#d32f2f" icon={<CancelOutlinedIcon />} />
      <MetricCard label="Tasa de aprobación" value={`${Number(summary.data.porcentajeAprobacion).toFixed(2)}%`} color="#7b1fa2" icon={<TrendingUpOutlinedIcon />} />
    </Box>}

    {audits.isLoading && <Box sx={{ minHeight: 260, display: 'grid', placeItems: 'center' }}><CircularProgress /></Box>}
    {audits.isError && <Alert severity="error">{getErrorMessage(audits.error, 'No fue posible cargar la auditoría')}</Alert>}
    {audits.data && (audits.data.content.length ? <Paper variant="outlined">
      <TableContainer><Table size="small">
        <TableHead><TableRow>
          <TableCell>Fecha</TableCell><TableCell>Venta</TableCell><TableCell>Cliente</TableCell>
          <TableCell>Agente</TableCell><TableCell>Decisión</TableCell><TableCell>Operador</TableCell>
          <TableCell>Motivo</TableCell><TableCell align="right">Detalle</TableCell>
        </TableRow></TableHead>
        <TableBody>{audits.data.content.map((audit) => <TableRow hover key={audit.id}>
          <TableCell>{formatDateTime(audit.fecha)}</TableCell>
          <TableCell><Typography variant="body2" sx={{ fontWeight: 600 }}>#{audit.ventaId}</Typography><Typography variant="caption" color="text.secondary">{audit.codigoLlamada}</Typography></TableCell>
          <TableCell>{audit.nombreCliente}</TableCell><TableCell>{audit.agenteUsername}</TableCell>
          <TableCell><Chip size="small" variant="outlined" label={audit.estadoNuevo} color={audit.estadoNuevo === 'APROBADA' ? 'success' : 'error'} /></TableCell>
          <TableCell>{audit.usuarioUsername}</TableCell>
          <TableCell sx={{ maxWidth: 220 }}><Typography variant="body2" noWrap title={audit.motivo ?? ''}>{audit.motivo || '—'}</Typography></TableCell>
          <TableCell align="right"><Tooltip title="Ver detalle"><IconButton size="small" onClick={() => setSelected(audit)}><VisibilityOutlinedIcon fontSize="small" /></IconButton></Tooltip></TableCell>
        </TableRow>)}</TableBody>
      </Table></TableContainer>
      <TablePagination component="div" count={audits.data.totalElements} page={pageNumber} rowsPerPage={audits.data.size}
        onPageChange={(_, next) => setPageNumber(next)} rowsPerPageOptions={[audits.data.size]}
        labelDisplayedRows={({ from, to, count }) => `${from}–${to} de ${count}`} />
    </Paper> : <Paper variant="outlined" sx={{ p: 5, textAlign: 'center' }}><Typography color="text.secondary">No hay decisiones auditadas para los criterios seleccionados.</Typography></Paper>)}
    <AuditoriaDetalleDialog auditoria={selected} onClose={() => setSelected(null)} />
  </>
}

function MetricCard({ label, value, color, icon }: { label: string; value: string | number; color: string; icon: React.ReactNode }) {
  return <Card><CardContent><Stack direction="row" spacing={2} sx={{ alignItems: 'center' }}>
    <Box sx={{ width: 46, height: 46, borderRadius: 2, display: 'grid', placeItems: 'center', bgcolor: `${color}18`, color }}>{icon}</Box>
    <Box><Typography variant="body2" color="text.secondary">{label}</Typography><Typography variant="h5">{value}</Typography></Box>
  </Stack></CardContent></Card>
}
