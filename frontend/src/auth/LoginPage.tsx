import LockOutlinedIcon from '@mui/icons-material/LockOutlined'
import VisibilityOffOutlinedIcon from '@mui/icons-material/VisibilityOffOutlined'
import VisibilityOutlinedIcon from '@mui/icons-material/VisibilityOutlined'
import { zodResolver } from '@hookform/resolvers/zod'
import { Alert, Avatar, Box, Button, Card, CardContent, CircularProgress, IconButton, InputAdornment, Stack, TextField, Typography } from '@mui/material'
import axios from 'axios'
import { useState } from 'react'
import { Controller, useForm } from 'react-hook-form'
import { Navigate, useLocation, useNavigate } from 'react-router-dom'
import { z } from 'zod'
import type { ErrorResponse } from '../api/types'
import { useAuth } from './AuthContext'
import { roleHome } from './roleHome'

const schema = z.object({
  username: z.string().trim().min(1, 'Ingresa tu usuario'),
  password: z.string().min(1, 'Ingresa tu contraseña'),
})

type FormValues = z.infer<typeof schema>

export function LoginPage() {
  const { session, login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [error, setError] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const { control, handleSubmit, formState: { errors, isSubmitting } } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { username: '', password: '' },
  })

  if (session) return <Navigate to={roleHome[session.rol]} replace />

  const submit = async (values: FormValues) => {
    setError('')
    try {
      const nextSession = await login(values)
      const requestedPath = (location.state as { from?: { pathname?: string } } | null)?.from?.pathname
      navigate(requestedPath || roleHome[nextSession.rol], { replace: true })
    } catch (requestError) {
      const message = axios.isAxiosError<ErrorResponse>(requestError)
        ? requestError.response?.data?.message
        : undefined
      setError(message ?? 'No fue posible iniciar sesión. Inténtalo nuevamente.')
    }
  }

  return (
    <Box sx={{ minHeight: '100vh', display: 'grid', placeItems: 'center', p: 2,
      background: 'linear-gradient(145deg, #e8f0fe 0%, #f7f9fc 45%, #dbe8ff 100%)' }}>
      <Card sx={{ width: '100%', maxWidth: 420 }}>
        <CardContent sx={{ p: { xs: 3, sm: 5 } }}>
          <Stack component="form" spacing={3} onSubmit={handleSubmit(submit)}>
            <Stack spacing={1} sx={{ alignItems: 'center' }}>
              <Avatar sx={{ bgcolor: 'primary.main', width: 52, height: 52 }}><LockOutlinedIcon /></Avatar>
              <Typography variant="h4">Telco Ventas</Typography>
              <Typography color="text.secondary">Ingresa para gestionar tus operaciones</Typography>
            </Stack>
            {error && <Alert severity="error">{error}</Alert>}
            <Controller name="username" control={control} render={({ field }) => (
              <TextField {...field} autoFocus label="Usuario" autoComplete="username"
                error={Boolean(errors.username)} helperText={errors.username?.message} />
            )} />
            <Controller name="password" control={control} render={({ field }) => (
              <TextField {...field} type={showPassword ? 'text' : 'password'} label="Contraseña" autoComplete="current-password"
                error={Boolean(errors.password)} helperText={errors.password?.message}
                slotProps={{ input: { endAdornment: (
                  <InputAdornment position="end">
                    <IconButton
                      aria-label={showPassword ? 'Ocultar contraseña' : 'Mostrar contraseña'}
                      aria-pressed={showPassword}
                      edge="end"
                      onClick={() => setShowPassword((visible) => !visible)}
                      onMouseDown={(event) => event.preventDefault()}
                    >
                      {showPassword ? <VisibilityOffOutlinedIcon /> : <VisibilityOutlinedIcon />}
                    </IconButton>
                  </InputAdornment>
                ) } }} />
            )} />
            <Button type="submit" variant="contained" size="large" disabled={isSubmitting}>
              {isSubmitting ? <CircularProgress size={24} color="inherit" /> : 'Iniciar sesión'}
            </Button>
          </Stack>
        </CardContent>
      </Card>
    </Box>
  )
}
