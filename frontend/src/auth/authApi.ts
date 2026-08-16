import { apiClient } from '../api/client'
import type { LoginRequest, Session } from './types'

export async function loginRequest(credentials: LoginRequest) {
  const { data } = await apiClient.post<Session>('/auth/login', credentials)
  return data
}
