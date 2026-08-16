import SaveOutlinedIcon from '@mui/icons-material/SaveOutlined'
import { zodResolver } from '@hookform/resolvers/zod'
import { Alert, Box, Button, Card, CardContent, CircularProgress, Snackbar, TextField, Typography } from '@mui/material'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { Controller, useForm } from 'react-hook-form'
import { useNavigate } from 'react-router-dom'
import { z } from 'zod'
import { getErrorMessage } from '../../../shared/utils/errors'
import { crearVenta } from '../api/ventasApi'

const schema = z.object({
  dniCliente: z.string().regex(/^(\d{8}|\d{11})$/, 'Debe tener 8 dígitos para DNI o 11 para RUC'),
  nombreCliente: z.string().trim().min(1, 'El nombre es obligatorio').max(150),
  telefonoCliente: z.string().regex(/^\d{9}$/, 'Debe tener exactamente 9 dígitos'),
  direccionCliente: z.string().trim().min(1, 'La dirección es obligatoria').max(255),
  planActual: z.string().trim().min(1, 'El plan actual es obligatorio').max(50),
  planNuevo: z.string().trim().min(1, 'El plan nuevo es obligatorio').max(50),
  codigoLlamada: z.string().trim().min(1, 'El código es obligatorio').max(50),
  producto: z.string().min(1),
  monto: z.string().regex(/^\d{1,8}(\.\d{1,2})?$/, 'Ingresa un monto válido con máximo 2 decimales')
    .refine((value) => Number(value) > 0, 'El monto debe ser mayor que cero'),
})
type FormValues = z.infer<typeof schema>

const defaults: FormValues = { dniCliente: '', nombreCliente: '', telefonoCliente: '', direccionCliente: '', planActual: '', planNuevo: '', codigoLlamada: '', producto: 'FIJA_HOGAR', monto: '' }

export function NuevaVentaPage() {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const { control, handleSubmit, formState: { errors }, reset } = useForm<FormValues>({ resolver: zodResolver(schema), defaultValues: defaults })
  const mutation = useMutation({
    mutationFn: (values: FormValues) => crearVenta({ ...values, monto: Number(values.monto) }),
    onSuccess: () => { queryClient.invalidateQueries({ queryKey: ['mis-ventas'] }); reset(defaults) },
  })

  const fields: Array<{ name: keyof FormValues; label: string; type?: string; full?: boolean }> = [
    { name: 'dniCliente', label: 'DNI o RUC' }, { name: 'nombreCliente', label: 'Nombre del cliente' },
    { name: 'telefonoCliente', label: 'Teléfono' }, { name: 'direccionCliente', label: 'Dirección', full: true },
    { name: 'planActual', label: 'Plan actual' }, { name: 'planNuevo', label: 'Plan nuevo' },
    { name: 'codigoLlamada', label: 'Código de llamada' }, { name: 'producto', label: 'Producto' },
    { name: 'monto', label: 'Monto', type: 'number' },
  ]

  return <>
    <Typography variant="h4" gutterBottom>Nueva venta</Typography>
    <Typography color="text.secondary" sx={{ mb: 3 }}>Registra los datos acordados con el cliente. La venta quedará pendiente de validación.</Typography>
    <Card><CardContent sx={{ p: { xs: 2, sm: 4 } }}>
      {mutation.isError && <Alert severity="error" sx={{ mb: 3 }}>{getErrorMessage(mutation.error, 'No fue posible registrar la venta')}</Alert>}
      <Box component="form" onSubmit={handleSubmit((values) => mutation.mutate(values))}
        sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: 'repeat(2, 1fr)' }, gap: 2.5 }}>
        {fields.map((item) => <Controller key={item.name} name={item.name} control={control} render={({ field }) => (
          <TextField {...field} label={item.label} type={item.type} disabled={item.name === 'producto'}
            error={Boolean(errors[item.name])} helperText={errors[item.name]?.message}
            slotProps={item.type === 'number' ? { htmlInput: { min: 0.01, step: 0.01 } } : undefined}
            sx={{ gridColumn: item.full ? { sm: '1 / -1' } : undefined }} />
        )} />)}
        <Box sx={{ gridColumn: { sm: '1 / -1' }, display: 'flex', justifyContent: 'flex-end', gap: 2 }}>
          <Button onClick={() => navigate('/agente/mis-ventas')}>Cancelar</Button>
          <Button type="submit" variant="contained" startIcon={!mutation.isPending && <SaveOutlinedIcon />} disabled={mutation.isPending}>
            {mutation.isPending ? <CircularProgress size={24} color="inherit" /> : 'Registrar venta'}
          </Button>
        </Box>
      </Box>
    </CardContent></Card>
    <Snackbar open={mutation.isSuccess} autoHideDuration={4000} onClose={() => mutation.reset()} message="Venta registrada correctamente" />
  </>
}
