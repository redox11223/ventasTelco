import AdminPanelSettingsOutlinedIcon from '@mui/icons-material/AdminPanelSettingsOutlined'
import { Card, CardContent, Stack, Typography } from '@mui/material'

export function AdminPage() {
  return <Card sx={{ maxWidth: 680, mx: 'auto', mt: 4 }}><CardContent sx={{ p: 4 }}>
    <Stack spacing={2} sx={{ alignItems: 'center', textAlign: 'center' }}>
      <AdminPanelSettingsOutlinedIcon color="primary" sx={{ fontSize: 64 }} />
      <Typography variant="h5">Administración</Typography>
      <Typography color="text.secondary">Este rol no tiene módulos administrativos habilitados en la versión actual.</Typography>
    </Stack>
  </CardContent></Card>
}
