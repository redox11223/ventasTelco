import CalendarMonthOutlinedIcon from '@mui/icons-material/CalendarMonthOutlined'
import CheckCircleOutlinedIcon from '@mui/icons-material/CheckCircleOutlined'
import PaidOutlinedIcon from '@mui/icons-material/PaidOutlined'
import PendingActionsOutlinedIcon from '@mui/icons-material/PendingActionsOutlined'
import { Alert, Box, Button, Card, CardContent, CircularProgress, Stack, TextField, Typography } from '@mui/material'
import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { Bar, BarChart, CartesianGrid, Cell, Legend, Line, LineChart, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { getErrorMessage } from '../../../shared/utils/errors'
import { formatCurrency, formatDate } from '../../../shared/utils/format'
import { obtenerResumen } from '../api/reportesApi'

function localDate(date: Date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function currentMonth() {
  const now = new Date()
  return { desde: localDate(new Date(now.getFullYear(), now.getMonth(), 1)), hasta: localDate(now) }
}

const stateColors = ['#f9a825', '#2e7d32', '#d32f2f']

export function ResumenPage() {
  const [range, setRange] = useState(currentMonth)
  const [draft, setDraft] = useState(currentMonth)
  const invalidRange = !draft.desde || !draft.hasta || draft.desde > draft.hasta
  const query = useQuery({ queryKey: ['resumen', range], queryFn: () => obtenerResumen(range.desde, range.hasta) })

  const states = query.data ? [
    { name: 'Pendientes', value: query.data.conteosPorEstado.PENDIENTE },
    { name: 'Aprobadas', value: query.data.conteosPorEstado.APROBADA },
    { name: 'Rechazadas', value: query.data.conteosPorEstado.RECHAZADA },
  ] : []
  const daily = query.data ? Object.entries(query.data.ventasPorDia).map(([fecha, value]) => ({
    fecha, etiqueta: formatDate(fecha), cantidad: value.count, monto: Number(value.monto),
  })) : []

  return <>
    <Typography variant="h4" gutterBottom>Resumen de ventas</Typography>
    <Typography color="text.secondary" sx={{ mb: 3 }}>Indicadores consolidados de tu equipo para el periodo seleccionado.</Typography>
    <Box component="form" onSubmit={(event) => { event.preventDefault(); if (!invalidRange) setRange(draft) }}
      sx={{ display: 'flex', gap: 2, flexWrap: 'wrap', mb: 3 }}>
      <TextField size="small" type="date" label="Desde" value={draft.desde} slotProps={{ inputLabel: { shrink: true } }}
        onChange={(event) => setDraft({ ...draft, desde: event.target.value })} />
      <TextField size="small" type="date" label="Hasta" value={draft.hasta} slotProps={{ inputLabel: { shrink: true } }}
        onChange={(event) => setDraft({ ...draft, hasta: event.target.value })} error={draft.desde > draft.hasta} />
      <Button type="submit" variant="contained" startIcon={<CalendarMonthOutlinedIcon />} disabled={invalidRange}>Consultar</Button>
    </Box>

    {query.isLoading && <Box sx={{ minHeight: 300, display: 'grid', placeItems: 'center' }}><CircularProgress /></Box>}
    {query.isError && <Alert severity="error">{getErrorMessage(query.error, 'No fue posible cargar el resumen')}</Alert>}
    {query.data && <Stack spacing={3}>
      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: 'repeat(2, 1fr)', lg: 'repeat(4, 1fr)' }, gap: 2 }}>
        <MetricCard label="Pendientes" value={String(query.data.conteosPorEstado.PENDIENTE)} color="#f9a825" icon={<PendingActionsOutlinedIcon />} />
        <MetricCard label="Aprobadas" value={String(query.data.conteosPorEstado.APROBADA)} color="#2e7d32" icon={<CheckCircleOutlinedIcon />} />
        <MetricCard label="Rechazadas" value={String(query.data.conteosPorEstado.RECHAZADA)} color="#d32f2f" icon={<PendingActionsOutlinedIcon />} />
        <MetricCard label="Monto aprobado" value={formatCurrency(query.data.montoTotalAprobadas)} color="#0b57d0" icon={<PaidOutlinedIcon />} />
      </Box>
      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', lg: 'minmax(300px, 1fr) minmax(0, 2fr)' }, gap: 3 }}>
        <ChartCard title="Distribución por estado">
          <ResponsiveContainer width="100%" height={300}>
            <PieChart><Pie data={states} dataKey="value" nameKey="name" innerRadius={55} outerRadius={90} paddingAngle={3}>
              {states.map((item, index) => <Cell key={item.name} fill={stateColors[index]} />)}
            </Pie><Tooltip /><Legend /></PieChart>
          </ResponsiveContainer>
        </ChartCard>
        <ChartCard title="Ventas registradas por día">
          {daily.length ? <ResponsiveContainer width="100%" height={300}>
            <BarChart data={daily}><CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="etiqueta" /><YAxis allowDecimals={false} />
              <Tooltip /><Legend /><Bar dataKey="cantidad" name="Cantidad" fill="#0b57d0" radius={[5, 5, 0, 0]} />
            </BarChart>
          </ResponsiveContainer> : <EmptyChart />}
        </ChartCard>
      </Box>
      <ChartCard title="Monto diario de ventas">
        {daily.length ? <ResponsiveContainer width="100%" height={280}>
          <LineChart data={daily}><CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="etiqueta" /><YAxis />
            <Tooltip formatter={(value) => formatCurrency(Number(value))} /><Legend />
            <Line type="monotone" dataKey="monto" name="Monto" stroke="#2e7d32" strokeWidth={3} activeDot={{ r: 6 }} />
          </LineChart>
        </ResponsiveContainer> : <EmptyChart />}
      </ChartCard>
    </Stack>}
  </>
}

function MetricCard({ label, value, color, icon }: { label: string; value: string; color: string; icon: React.ReactNode }) {
  return <Card><CardContent><Stack direction="row" spacing={2} sx={{ alignItems: 'center' }}>
    <Box sx={{ width: 46, height: 46, borderRadius: 2, display: 'grid', placeItems: 'center', bgcolor: `${color}18`, color }}>{icon}</Box>
    <Box><Typography variant="body2" color="text.secondary">{label}</Typography><Typography variant="h5">{value}</Typography></Box>
  </Stack></CardContent></Card>
}

function ChartCard({ title, children }: { title: string; children: React.ReactNode }) {
  return <Card><CardContent><Typography variant="h6" sx={{ mb: 2 }}>{title}</Typography>{children}</CardContent></Card>
}

function EmptyChart() {
  return <Box sx={{ height: 280, display: 'grid', placeItems: 'center' }}><Typography color="text.secondary">No hay ventas en este periodo.</Typography></Box>
}
