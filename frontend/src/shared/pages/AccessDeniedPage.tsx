import BlockOutlinedIcon from '@mui/icons-material/BlockOutlined'
import { Button, Card, CardContent, Stack, Typography } from '@mui/material'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../auth/AuthContext'
import { roleHome } from '../../auth/roleHome'

export function AccessDeniedPage() {
  const { session } = useAuth()
  const navigate = useNavigate()
  return <Card sx={{ maxWidth: 560, mx: 'auto', mt: 5 }}><CardContent>
    <Stack spacing={2} sx={{ alignItems: 'center', textAlign: 'center' }}>
      <BlockOutlinedIcon color="error" sx={{ fontSize: 60 }} />
      <Typography variant="h5">Acceso denegado</Typography>
      <Typography color="text.secondary">Tu rol no tiene permisos para acceder a esta sección.</Typography>
      <Button variant="contained" onClick={() => navigate(session ? roleHome[session.rol] : '/login')}>Volver al inicio</Button>
    </Stack>
  </CardContent></Card>
}
