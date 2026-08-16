import { Box, CircularProgress } from '@mui/material'

export default function App() {
  return (
    <Box sx={{ minHeight: '100vh', display: 'grid', placeItems: 'center' }}>
      <CircularProgress aria-label="Cargando aplicación" />
    </Box>
  )
}
