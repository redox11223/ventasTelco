import AssessmentOutlinedIcon from '@mui/icons-material/AssessmentOutlined'
import GroupOutlinedIcon from '@mui/icons-material/GroupOutlined'
import LogoutIcon from '@mui/icons-material/Logout'
import MenuIcon from '@mui/icons-material/Menu'
import PendingActionsOutlinedIcon from '@mui/icons-material/PendingActionsOutlined'
import PointOfSaleOutlinedIcon from '@mui/icons-material/PointOfSaleOutlined'
import ReceiptLongOutlinedIcon from '@mui/icons-material/ReceiptLongOutlined'
import FactCheckOutlinedIcon from '@mui/icons-material/FactCheckOutlined'
import { AppBar, Avatar, Box, Divider, Drawer, IconButton, List, ListItemButton, ListItemIcon, ListItemText, Stack, Toolbar, Tooltip, Typography, useMediaQuery, useTheme } from '@mui/material'
import { useState } from 'react'
import { Outlet, useLocation, useNavigate } from 'react-router-dom'
import type { Rol } from '../api/types'
import { useAuth } from '../auth/AuthContext'

const drawerWidth = 250

const menuByRole: Record<Rol, Array<{ label: string; path: string; icon: React.ReactNode }>> = {
  AGENTE: [
    { label: 'Mis ventas', path: '/agente/mis-ventas', icon: <ReceiptLongOutlinedIcon /> },
    { label: 'Nueva venta', path: '/agente/nueva-venta', icon: <PointOfSaleOutlinedIcon /> },
  ],
  BACKOFFICE: [
    { label: 'Ventas pendientes', path: '/backoffice/pendientes', icon: <PendingActionsOutlinedIcon /> },
  ],
  SUPERVISOR: [
    { label: 'Ventas del equipo', path: '/supervisor/equipo', icon: <GroupOutlinedIcon /> },
    { label: 'Resumen', path: '/supervisor/resumen', icon: <AssessmentOutlinedIcon /> },
  ],
  ADMIN: [
    { label: 'Auditoría de ventas', path: '/admin/auditoria', icon: <FactCheckOutlinedIcon /> },
  ],
}

export function AppLayout() {
  const theme = useTheme()
  const desktop = useMediaQuery(theme.breakpoints.up('md'))
  const [mobileOpen, setMobileOpen] = useState(false)
  const { session, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  if (!session) return null

  const closeSession = () => {
    logout()
    navigate('/login', { replace: true })
  }

  const drawer = (
    <Box sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
      <Toolbar><Typography variant="h6" color="primary">Telco Ventas</Typography></Toolbar>
      <Divider />
      <List sx={{ px: 1, flex: 1 }}>
        {menuByRole[session.rol].map((item) => (
          <ListItemButton key={item.path} selected={location.pathname === item.path}
            onClick={() => { navigate(item.path); setMobileOpen(false) }} sx={{ borderRadius: 2, mb: 0.5 }}>
            <ListItemIcon>{item.icon}</ListItemIcon>
            <ListItemText primary={item.label} />
          </ListItemButton>
        ))}
      </List>
      <Divider />
      <List sx={{ px: 1 }}>
        <ListItemButton onClick={closeSession} sx={{ borderRadius: 2 }}>
          <ListItemIcon><LogoutIcon /></ListItemIcon><ListItemText primary="Cerrar sesión" />
        </ListItemButton>
      </List>
    </Box>
  )

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh' }}>
      <AppBar position="fixed" color="inherit" elevation={0}
        sx={{ borderBottom: 1, borderColor: 'divider', width: { md: `calc(100% - ${drawerWidth}px)` }, ml: { md: `${drawerWidth}px` } }}>
        <Toolbar>
          {!desktop && <IconButton edge="start" onClick={() => setMobileOpen(true)} sx={{ mr: 1 }}><MenuIcon /></IconButton>}
          <Box sx={{ flex: 1 }} />
          <Stack direction="row" spacing={1.5} sx={{ alignItems: 'center' }}>
            <Box sx={{ textAlign: 'right' }}>
              <Typography variant="body2" sx={{ fontWeight: 700 }}>{session.username}</Typography>
              <Typography variant="caption" color="text.secondary">{session.rol}</Typography>
            </Box>
            <Tooltip title="Sesión activa"><Avatar sx={{ bgcolor: 'primary.main' }}>{session.username[0]?.toUpperCase()}</Avatar></Tooltip>
          </Stack>
        </Toolbar>
      </AppBar>
      <Box component="nav" sx={{ width: { md: drawerWidth }, flexShrink: { md: 0 } }}>
        <Drawer variant={desktop ? 'permanent' : 'temporary'} open={desktop || mobileOpen}
          onClose={() => setMobileOpen(false)} ModalProps={{ keepMounted: true }}
          sx={{ '& .MuiDrawer-paper': { width: drawerWidth } }}>{drawer}</Drawer>
      </Box>
      <Box component="main" sx={{ flexGrow: 1, width: { md: `calc(100% - ${drawerWidth}px)` }, p: { xs: 2, sm: 3 } }}>
        <Toolbar />
        <Outlet />
      </Box>
    </Box>
  )
}
