import axios from 'axios'
import type { ErrorResponse } from '../../api/types'

export function getErrorMessage(error: unknown, fallback = 'Ocurrió un error inesperado') {
  if (axios.isAxiosError<ErrorResponse>(error)) return error.response?.data?.message ?? fallback
  return fallback
}
