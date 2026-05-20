<script setup lang="ts">
import { ref, watch } from 'vue'
import type { TaskList } from '@/types'

interface Props {
  modelValue: boolean
  list?: TaskList | null
  isDuplicate: (name: string, excludeId?: string) => boolean
}

const props = defineProps<Props>()
const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
  (e: 'submit', name: string, list?: TaskList | null): void
}>()

const name = ref('')
const errorMessage = ref<string | null>(null)
const formRef = ref()
const submitting = ref(false)

const rules = [
  (v: string) => !!v?.trim() || 'Nome é obrigatório',
  (v: string) => v.trim().length <= 80 || 'Máximo de 80 caracteres',
  (v: string) =>
    !props.isDuplicate(v, props.list?.id) || 'Já existe uma lista com este nome',
]

watch(
  () => props.modelValue,
  (open) => {
    if (open) {
      name.value = props.list?.name ?? ''
      errorMessage.value = null
      submitting.value = false
    }
  },
)

async function submit() {
  errorMessage.value = null
  const { valid } = await formRef.value.validate()
  if (!valid) return
  submitting.value = true
  emit('submit', name.value.trim(), props.list)
}

function setError(message: string | null) {
  errorMessage.value = message
  submitting.value = false
}

function close() {
  emit('update:modelValue', false)
}

defineExpose({ setError })
</script>

<template>
  <v-dialog :model-value="props.modelValue" max-width="480" persistent @update:model-value="emit('update:modelValue', $event)">
    <v-card rounded="lg">
      <v-card-title>{{ props.list ? 'Renomear lista' : 'Nova lista' }}</v-card-title>
      <v-card-text>
        <v-alert v-if="errorMessage" type="error" variant="tonal" density="comfortable" class="mb-3">
          {{ errorMessage }}
        </v-alert>
        <v-form ref="formRef" @submit.prevent="submit" lazy-validation>
          <v-text-field
            v-model="name"
            label="Nome da lista"
            :rules="rules"
            autofocus
            counter="80"
            maxlength="80"
          />
        </v-form>
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" :disabled="submitting" @click="close">Cancelar</v-btn>
        <v-btn color="primary" :loading="submitting" @click="submit">
          {{ props.list ? 'Renomear' : 'Criar' }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>
