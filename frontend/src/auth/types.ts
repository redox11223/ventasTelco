import type { Rol } from '../api/types'

export interface LoginRequest {
  username: string
  password: string
}

export interface Session {
  token: string
  usuarioId: number
  username: string
  rol: Rol
}

export interface AuthContextValue {
  session: Session | null
  login: (credentials: LoginRequest) => Promise<Session>
  logout: () => void
}
