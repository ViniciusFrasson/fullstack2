import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { authApi } from '@/services/authApi'
import type { AuthSession, LoginPayload, RegisterPayload, User } from '@/types'

export const useAuthStore = defineStore(
  'auth',
  () => {
    const session = ref<AuthSession | null>(null)
    const user = ref<User | null>(null)
    const initializing = ref(false)

    const isAuthenticated = computed(() => Boolean(session.value?.accessToken))

    async function register(payload: RegisterPayload) {
      return authApi.register(payload)
    }

    async function login(payload: LoginPayload) {
      const result = await authApi.login(payload)
      session.value = result
      user.value = {
        id: result.userId,
        name: result.name,
        email: result.email,
      }
    }

    async function logout() {
      session.value = null
      user.value = null
    }

    async function refresh(): Promise<string | undefined> {
      if (!session.value?.refreshToken) return undefined
      const result = await authApi.refresh(session.value.refreshToken)
      session.value = result
      user.value = { id: result.userId, name: result.name, email: result.email }
      return result.accessToken
    }

    async function loadProfile() {
      if (!isAuthenticated.value) return
      initializing.value = true
      try {
        user.value = await authApi.me()
      } finally {
        initializing.value = false
      }
    }

    return {
      session,
      user,
      initializing,
      isAuthenticated,
      register,
      login,
      logout,
      refresh,
      loadProfile,
    }
  },
  {
    persist: {
      key: 'jtech-tasklist:auth',
      pick: ['session', 'user'],
    },
  },
)
