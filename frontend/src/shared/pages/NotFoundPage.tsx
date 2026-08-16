import { Button, Stack, Typography } from '@mui/material'
import { useNavigate } from 'react-router-dom'

export function NotFoundPage() {
  const navigate = useNavigate()
  return <Stack spacing={2} sx={{ minHeight: '70vh', justifyContent: 'center', alignItems: 'center', textAlign: 'center' }}>
    <Typography variant="h2" color="primary">404</Typography>
    <Typography variant="h5">Página no encontrada</Typography>
    <Button variant="contained" onClick={() => navigate('/')}>Ir al inicio</Button>
  </Stack>
}
