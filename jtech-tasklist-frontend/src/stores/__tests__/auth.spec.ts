import { beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useAuthStore } from '../auth'

vi.mock('@/services/authApi', () => ({
  authApi: {
    register: vi.fn(),
    login: vi.fn(),
    refresh: vi.fn(),
    me: vi.fn(),
  },
}))

import { authApi } from '@/services/authApi'

const fakeSession = {
  userId: 'u1',
  name: 'Vinicius',
  email: 'v@example.com',
  tokenType: 'Bearer',
  accessToken: 'access',
  refreshToken: 'refresh',
  accessTokenExpiresAt: new Date(Date.now() + 60_000).toISOString(),
  refreshTokenExpiresAt: new Date(Date.now() + 600_000).toISOString(),
}

describe('useAuthStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('login persists session and reports authenticated state', async () => {
    ;(authApi.login as ReturnType<typeof vi.fn>).mockResolvedValue(fakeSession)
    const auth = useAuthStore()
    await auth.login({ email: 'v@example.com', password: 'secret123' })
    expect(auth.isAuthenticated).toBe(true)
    expect(auth.session?.accessToken).toBe('access')
    expect(auth.user?.email).toBe('v@example.com')
  })

  it('logout wipes session and user', async () => {
    const auth = useAuthStore()
    auth.session = fakeSession
    auth.user = { id: 'u1', name: 'V', email: 'v@example.com' }
    await auth.logout()
    expect(auth.session).toBeNull()
    expect(auth.user).toBeNull()
    expect(auth.isAuthenticated).toBe(false)
  })

  it('refresh returns the new access token and updates the session', async () => {
    const auth = useAuthStore()
    auth.session = fakeSession
    ;(authApi.refresh as ReturnType<typeof vi.fn>).mockResolvedValue({
      ...fakeSession,
      accessToken: 'NEW_ACCESS',
    })
    const newToken = await auth.refresh()
    expect(newToken).toBe('NEW_ACCESS')
    expect(auth.session?.accessToken).toBe('NEW_ACCESS')
  })
})
