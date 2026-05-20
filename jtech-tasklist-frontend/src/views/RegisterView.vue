<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { asApiErrorMessage } from '@/services/http'

const auth = useAuthStore()
const router = useRouter()

const form = reactive({ name: '', email: '', password: '', confirmPassword: '' })
const loading = ref(false)
const errorMessage = ref<string | null>(null)
const formRef = ref()

const nameRules = [
  (v: string) => !!v || 'Nome é obrigatório',
  (v: string) => v.trim().length >= 2 || 'Nome muito curto',
]
const emailRules = [
  (v: string) => !!v || 'E-mail é obrigatório',
  (v: string) => /.+@.+\..+/.test(v) || 'E-mail inválido',
]
const passwordRules = [
  (v: string) => !!v || 'Senha é obrigatória',
  (v: string) => v.length >= 6 || 'Mínimo de 6 caracteres',
]
const confirmRules = [
  (v: string) => !!v || 'Confirme a senha',
  (v: string) => v === form.password || 'As senhas não coincidem',
]

async function submit() {
  errorMessage.value = null
  const { valid } = await formRef.value.validate()
  if (!valid) return
  loading.value = true
  try {
    await auth.register({
      name: form.name.trim(),
      email: form.email.trim(),
      password: form.password,
    })
    await auth.login({ email: form.email.trim(), password: form.password })
    router.push('/')
  } catch (err) {
    errorMessage.value = asApiErrorMessage(err, 'Não foi possível criar a conta')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <v-container class="fill-height auth-bg" fluid>
    <v-row align="center" justify="center">
      <v-col cols="12" sm="8" md="6" lg="5">
        <v-card class="pa-6 elevation-8" rounded="xl">
          <div class="text-center mb-4">
            <v-icon size="56" color="primary">mdi-account-plus-outline</v-icon>
            <h1 class="text-h5 font-weight-bold mt-2">Criar conta</h1>
            <p class="text-body-2 text-medium-emphasis">
              Organize suas tarefas com listas categorizadas
            </p>
          </div>
          <v-alert
            v-if="errorMessage"
            type="error"
            density="comfortable"
            class="mb-4"
            variant="tonal"
            closable
            @click:close="errorMessage = null"
          >
            {{ errorMessage }}
          </v-alert>
          <v-form ref="formRef" @submit.prevent="submit" lazy-validation>
            <v-text-field
              v-model="form.name"
              label="Nome"
              prepend-inner-icon="mdi-account-outline"
              :rules="nameRules"
              required
            />
            <v-text-field
              v-model="form.email"
              label="E-mail"
              type="email"
              autocomplete="email"
              prepend-inner-icon="mdi-email-outline"
              :rules="emailRules"
              required
            />
            <v-text-field
              v-model="form.password"
              label="Senha"
              type="password"
              autocomplete="new-password"
              prepend-inner-icon="mdi-lock-outline"
              :rules="passwordRules"
              required
            />
            <v-text-field
              v-model="form.confirmPassword"
              label="Confirme a senha"
              type="password"
              autocomplete="new-password"
              prepend-inner-icon="mdi-lock-check-outline"
              :rules="confirmRules"
              required
            />
            <v-btn type="submit" color="primary" size="large" block :loading="loading" class="mt-2">
              Criar conta
            </v-btn>
          </v-form>
          <div class="text-center mt-4">
            <router-link to="/login" class="text-primary">Já tenho conta</router-link>
          </div>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<style scoped>
.auth-bg {
  background: linear-gradient(135deg, #e3f2fd 0%, #ede7f6 100%);
  min-height: 100vh;
}
</style>
