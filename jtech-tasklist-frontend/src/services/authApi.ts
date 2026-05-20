import { http } from './http'
import type { AuthSession, LoginPayload, RegisterPayload, User } from '@/types'

export const authApi = {
  async register(payload: RegisterPayload): Promise<User> {
    const { data } = await http.post<User>('/auth/register', payload)
    return data
  },
  async login(payload: LoginPayload): Promise<AuthSession> {
    const { data } = await http.post<AuthSession>('/auth/login', payload)
    return data
  },
  async refresh(refreshToken: string): Promise<AuthSession> {
    const { data } = await http.post<AuthSession>('/auth/refresh', { refreshToken })
    return data
  },
  async me(): Promise<User> {
    const { data } = await http.get<User>('/me')
    return data
  },
}
