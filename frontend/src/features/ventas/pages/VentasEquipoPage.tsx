import { Alert, Typography } from '@mui/material'
import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { obtenerAgentesEquipo } from '../../usuarios/api/usuariosApi'
import { getErrorMessage } from '../../../shared/utils/errors'
import { obtenerVentasEquipo } from '../api/ventasApi'
import { VentaDetalleDialog } from '../components/VentaDetalleDialog'
import { VentasFilters } from '../components/VentasFilters'
import { VentasTable } from '../components/VentasTable'
import type { Venta, VentaFilters } from '../types'

export function VentasEquipoPage() {
  const [filters, setFilters] = useState<VentaFilters>({})
  const [pageNumber, setPageNumber] = useState(0)
  const [selected, setSelected] = useState<Venta | null>(null)
  const agentes = useQuery({ queryKey: ['agentes-equipo'], queryFn: obtenerAgentesEquipo })
  const ventas = useQuery({
    queryKey: ['ventas-equipo', filters, pageNumber],
    queryFn: () => obtenerVentasEquipo({ ...filters, page: pageNumber, size: 20, sort: 'fechaRegistro,desc' }),
  })

  return <>
    <Typography variant="h4" gutterBottom>Ventas del equipo</Typography>
    <Typography color="text.secondary" sx={{ mb: 3 }}>Supervisa las operaciones registradas por tus agentes.</Typography>
    {agentes.isError && <Alert severity="warning" sx={{ mb: 2 }}>No se pudo cargar el selector de agentes.</Alert>}
    <VentasFilters value={filters} agentOptions={agentes.data ?? []}
      onApply={(next) => { setFilters(next); setPageNumber(0) }} />
    <VentasTable page={ventas.data} loading={ventas.isLoading} error={ventas.error ? getErrorMessage(ventas.error) : undefined}
      pageNumber={pageNumber} onPageChange={setPageNumber} onView={setSelected} />
    <VentaDetalleDialog venta={selected} onClose={() => setSelected(null)} />
  </>
}
