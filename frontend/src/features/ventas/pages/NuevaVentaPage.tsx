import SaveOutlinedIcon from '@mui/icons-material/SaveOutlined'
import HomeWorkOutlinedIcon from '@mui/icons-material/HomeWorkOutlined'
import { zodResolver } from '@hookform/resolvers/zod'
import { Alert, Box, Button, Card, CardContent, CircularProgress, MenuItem, Paper, Stack, TextField, Typography } from '@mui/material'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { Controller, useForm, useWatch } from 'react-hook-form'
import { useNavigate } from 'react-router-dom'
import { z } from 'zod'
import { getErrorMessage } from '../../../shared/utils/errors'
import { crearVenta } from '../api/ventasApi'
import type { CrearVentaPayload, PlanVenta } from '../types'

const planes: Array<{ value: PlanVenta; label: string }> = [
  { value: 'SIN_PLAN', label: 'Sin plan' },
  { value: 'INTERNET_50_MBPS', label: 'Internet 50 Mbps' },
  { value: 'INTERNET_100_MBPS', label: 'Internet 100 Mbps' },
  { value: 'INTERNET_150_MBPS', label: 'Internet 150 Mbps' },
  { value: 'INTERNET_200_MBPS', label: 'Internet 200 Mbps' },
  { value: 'INTERNET_300_MBPS', label: 'Internet 300 Mbps' },
  { value: 'INTERNET_400_MBPS', label: 'Internet 400 Mbps' },
  { value: 'INTERNET_500_MBPS', label: 'Internet 500 Mbps' },
  { value: 'INTERNET_600_MBPS', label: 'Internet 600 Mbps' },
]

const planCodes = planes.map((plan) => plan.value)
const newPlanCodes = planCodes.filter((plan) => plan !== 'SIN_PLAN')

const schema = z.object({
  dniCliente: z.string().regex(/^(\d{8}|\d{11})$/, 'Debe tener 8 dígitos para DNI o 11 para RUC'),
  nombreCliente: z.string().trim().min(1, 'El nombre es obligatorio').max(150),
  telefonoCliente: z.string().regex(/^\d{9}$/, 'Debe tener exactamente 9 dígitos'),
  direccionCliente: z.string().trim().min(1, 'La dirección es obligatoria').max(255),
  planActual: z.string().refine((value) => planCodes.includes(value as PlanVenta), 'Selecciona el plan actual'),
  planNuevo: z.string().refine(
    (value) => newPlanCodes.includes(value as Exclude<PlanVenta, 'SIN_PLAN'>),
    'Selecciona un plan nuevo',
  ),
  monto: z.string().regex(/^\d{1,8}(\.\d{1,2})?$/, 'Ingresa un monto válido con máximo 2 decimales')
    .refine((value) => Number(value) > 0, 'El monto debe ser mayor que cero'),
}).refine((values) => values.planActual !== values.planNuevo, {
  path: ['planNuevo'], message: 'El plan nuevo debe ser diferente al plan actual',
})

type FormValues = z.infer<typeof schema>

const defaults: FormValues = {
  dniCliente: '', nombreCliente: '', telefonoCliente: '', direccionCliente: '',
  planActual: 'SIN_PLAN', planNuevo: '', monto: '',
}

export function NuevaVentaPage() {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const { control, handleSubmit, formState: { errors }, reset, getValues, setValue } = useForm<FormValues>({
    resolver: zodResolver(schema), defaultValues: defaults,
  })
  const planActual = useWatch({ control, name: 'planActual' })
  const mutation = useMutation({
    mutationFn: (values: FormValues) => crearVenta({
      ...values,
      planActual: values.planActual as CrearVentaPayload['planActual'],
      planNuevo: values.planNuevo as CrearVentaPayload['planNuevo'],
      monto: Number(values.monto),
    }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['mis-ventas'] })
      reset(defaults)
    },
  })

  return <>
    <Typography variant="h4" gutterBottom>Nueva venta</Typography>
    <Typography color="text.secondary" sx={{ mb: 3 }}>Registra los datos acordados con el cliente. La venta quedará pendiente de validación.</Typography>
    <Card><CardContent sx={{ p: { xs: 2, sm: 4 } }}>
      {mutation.isError && <Alert severity="error" sx={{ mb: 3 }}>{getErrorMessage(mutation.error, 'No fue posible registrar la venta')}</Alert>}
      {mutation.data && <Alert severity="success" sx={{ mb: 3 }}>
        Venta registrada correctamente. Código generado: <strong>{mutation.data.codigoLlamada}</strong>
      </Alert>}
      <Box component="form" noValidate onSubmit={handleSubmit((values) => mutation.mutate(values))}
        sx={{
          display: 'grid', gridTemplateColumns: { xs: '1fr', sm: 'repeat(2, 1fr)' }, gap: 2.5,
          '& .MuiFormLabel-asterisk': { color: 'error.main' }
        }}>
        <Controller name="dniCliente" control={control} render={({ field }) => <TextField {...field} required label="DNI o RUC"
          error={Boolean(errors.dniCliente)} helperText={errors.dniCliente?.message} />} />
        <Controller name="nombreCliente" control={control} render={({ field }) => <TextField {...field} required label="Nombre del cliente"
          error={Boolean(errors.nombreCliente)} helperText={errors.nombreCliente?.message} />} />
        <Controller name="telefonoCliente" control={control} render={({ field }) => <TextField {...field} required label="Teléfono"
          error={Boolean(errors.telefonoCliente)} helperText={errors.telefonoCliente?.message} />} />
        <Controller name="monto" control={control} render={({ field }) => <TextField {...field} required label="Monto" type="number"
          error={Boolean(errors.monto)} helperText={errors.monto?.message}
          slotProps={{ htmlInput: { min: 0.01, step: 0.01 } }} />} />
        <Controller name="direccionCliente" control={control} render={({ field }) => <TextField {...field} required label="Dirección"
          error={Boolean(errors.direccionCliente)} helperText={errors.direccionCliente?.message}
          sx={{ gridColumn: { sm: '1 / -1' } }} />} />
        <Controller name="planActual" control={control} render={({ field }) => <TextField {...field} select label="Plan actual"
          error={Boolean(errors.planActual)} helperText={errors.planActual?.message}
          onChange={(event) => {
            field.onChange(event)
            if (getValues('planNuevo') === event.target.value) setValue('planNuevo', '')
          }}>
          {planes.map((plan) => <MenuItem key={plan.value} value={plan.value}>{plan.label}</MenuItem>)}
        </TextField>} />
        <Controller name="planNuevo" control={control} render={({ field }) => <TextField {...field} required select label="Plan nuevo"
          error={Boolean(errors.planNuevo)} helperText={errors.planNuevo?.message}>
          <MenuItem value="" disabled>Selecciona un plan</MenuItem>
          {planes.filter((plan) => plan.value !== 'SIN_PLAN').map((plan) => <MenuItem key={plan.value}
            value={plan.value} disabled={plan.value === planActual}>{plan.label}</MenuItem>)}
        </TextField>} />
        <Paper variant="outlined" sx={{ gridColumn: { sm: '1 / -1' }, p: 2, bgcolor: '#e8f0fe' }}>
          <Stack direction="row" spacing={1.5} sx={{ alignItems: 'center' }}>
            <HomeWorkOutlinedIcon color="primary" />
            <Box><Typography variant="caption" color="text.secondary">Producto</Typography>
              <Typography sx={{ fontWeight: 700 }}>Fija Hogar</Typography></Box>
          </Stack>
        </Paper>
        <Box sx={{ gridColumn: { sm: '1 / -1' }, display: 'flex', justifyContent: 'flex-end', gap: 2 }}>
          <Button onClick={() => navigate('/agente/mis-ventas')}>Cancelar</Button>
          <Button type="submit" variant="contained" startIcon={!mutation.isPending && <SaveOutlinedIcon />} disabled={mutation.isPending}>
            {mutation.isPending ? <CircularProgress size={24} color="inherit" /> : 'Registrar venta'}
          </Button>
        </Box>
      </Box>
    </CardContent></Card>
  </>
}
