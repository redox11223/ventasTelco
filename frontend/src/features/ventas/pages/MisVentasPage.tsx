import { Typography } from '@mui/material'
import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { getErrorMessage } from '../../../shared/utils/errors'
import { obtenerMisVentas } from '../api/ventasApi'
import { VentaDetalleDialog } from '../components/VentaDetalleDialog'
import { VentasFilters } from '../components/VentasFilters'
import { VentasTable } from '../components/VentasTable'
import type { Venta, VentaFilters } from '../types'

export function MisVentasPage() {
  const [filters, setFilters] = useState<VentaFilters>({})
  const [pageNumber, setPageNumber] = useState(0)
  const [selected, setSelected] = useState<Venta | null>(null)
  const query = useQuery({
    queryKey: ['mis-ventas', filters, pageNumber],
    queryFn: () => obtenerMisVentas({ ...filters, page: pageNumber, size: 20, sort: 'fechaRegistro,desc' }),
  })

  return <>
    <Typography variant="h4" gutterBottom>Mis ventas</Typography>
    <Typography color="text.secondary" sx={{ mb: 3 }}>Consulta el estado y detalle de tus ventas registradas.</Typography>
    <VentasFilters value={filters} onApply={(next) => { setFilters(next); setPageNumber(0) }} />
    <VentasTable page={query.data} loading={query.isLoading} error={query.error ? getErrorMessage(query.error) : undefined}
      pageNumber={pageNumber} onPageChange={setPageNumber} onView={setSelected} />
    <VentaDetalleDialog venta={selected} onClose={() => setSelected(null)} />
  </>
}
