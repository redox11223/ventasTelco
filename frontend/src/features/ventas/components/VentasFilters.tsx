import SearchIcon from '@mui/icons-material/Search'
import { Box, Button, MenuItem, TextField } from '@mui/material'
import { useState } from 'react'
import type { EstadoVenta } from '../../../api/types'
import type { VentaFilters } from '../types'

interface Props {
  value: VentaFilters
  onApply: (filters: VentaFilters) => void
  agentOptions?: Array<{ id: number; username: string }>
}

export function VentasFilters({ value, onApply, agentOptions }: Props) {
  const [draft, setDraft] = useState(value)

  return <Box component="form" onSubmit={(event) => { event.preventDefault(); onApply(draft) }}
    sx={{ display: 'flex', gap: 2, flexWrap: 'wrap', mb: 3, alignItems: 'center' }}>
    <TextField select size="small" label="Estado" value={draft.estado ?? ''} sx={{ minWidth: 160 }}
      onChange={(event) => setDraft({ ...draft, estado: event.target.value as EstadoVenta | '' })}>
      <MenuItem value="">Todos</MenuItem><MenuItem value="PENDIENTE">Pendiente</MenuItem>
      <MenuItem value="APROBADA">Aprobada</MenuItem><MenuItem value="RECHAZADA">Rechazada</MenuItem>
    </TextField>
    {agentOptions && <TextField select size="small" label="Agente" value={draft.agenteId ?? ''} sx={{ minWidth: 180 }}
      onChange={(event) => setDraft({ ...draft, agenteId: event.target.value === '' ? '' : Number(event.target.value) })}>
      <MenuItem value="">Todos</MenuItem>{agentOptions.map((agent) => <MenuItem key={agent.id} value={agent.id}>{agent.username}</MenuItem>)}
    </TextField>}
    <TextField size="small" label="Desde" type="date" value={draft.desde ?? ''} slotProps={{ inputLabel: { shrink: true } }}
      onChange={(event) => setDraft({ ...draft, desde: event.target.value })} />
    <TextField size="small" label="Hasta" type="date" value={draft.hasta ?? ''} slotProps={{ inputLabel: { shrink: true } }}
      onChange={(event) => setDraft({ ...draft, hasta: event.target.value })} />
    <Button type="submit" variant="contained" startIcon={<SearchIcon />}>Aplicar</Button>
    <Button onClick={() => { setDraft({}); onApply({}) }}>Limpiar</Button>
  </Box>
}
