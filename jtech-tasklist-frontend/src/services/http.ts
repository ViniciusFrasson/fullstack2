import axios, { AxiosError, type AxiosInstance, type InternalAxiosRequestConfig } from 'axios'
import type { Router } from 'vue-router'
import type { useAuthStore } from '@/stores/auth'

const baseURL = import.meta.env.VITE_API_BASE_URL ?? '/api/v1'

export const http: AxiosInstance = axios.create({
  baseURL,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15_000,
})

let refreshInFlight: Promise<string | null> | null = null

export function installAuthAxiosInterceptor(
  auth: ReturnType<typeof useAuthStore>,
  router: Router,
) {
  http.interceptors.request.use((config: InternalAxiosRequestConfig) => {
    const token = auth.session?.accessToken
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  })

  http.interceptors.response.use(
    (res) => res,
    async (error: AxiosError) => {
      const original = error.config as (InternalAxiosRequestConfig & { _retry?: boolean }) | undefined
      const status = error.response?.status

      const isAuthEndpoint = (original?.url ?? '').includes('/auth/')
      if (status === 401 && original && !original._retry && !isAuthEndpoint && auth.session?.refreshToken) {
        original._retry = true
        try {
          refreshInFlight ??= auth
            .refresh()
            .then((token) => token ?? null)
            .catch(() => null)
            .finally(() => {
              refreshInFlight = null
            })
          const newToken = await refreshInFlight
          if (newToken) {
            if (!original.headers) original.headers = {} as never
            ;(original.headers as Record<string, string>).Authorization = `Bearer ${newToken}`
            return http.request(original)
          }
        } catch {
          /* fall through */
        }
        await auth.logout()
        await router.push({ name: 'login', query: { reason: 'expired' } })
      }

      return Promise.reject(error)
    },
  )
}

export function asApiErrorMessage(err: unknown, fallback = 'Unexpected error'): string {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data as { message?: string; subErrors?: Array<{ message?: string }> } | undefined
    if (data?.subErrors?.length) {
      return data.subErrors.map((s) => s.message).filter(Boolean).join(' • ')
    }
    if (data?.message) return data.message
    if (err.message) return err.message
  }
  if (err instanceof Error) return err.message
  return fallback
}
