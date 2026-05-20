<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import type { Task } from '@/types'

interface Props {
  modelValue: boolean
  task?: Task | null
  tasklistId: string | null
  isDuplicate: (title: string, tasklistId: string, excludeId?: string) => boolean
}

const props = defineProps<Props>()
const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
  (e: 'submit', payload: { title: string; description: string; completed: boolean }, task?: Task | null): void
}>()

const form = reactive({ title: '', description: '', completed: false })
const errorMessage = ref<string | null>(null)
const formRef = ref()
const submitting = ref(false)

const titleRules = [
  (v: string) => !!v?.trim() || 'Título é obrigatório',
  (v: string) => v.trim().length <= 140 || 'Máximo de 140 caracteres',
  (v: string) => {
    if (!props.tasklistId) return true
    return !props.isDuplicate(v, props.tasklistId, props.task?.id) || 'Já existe uma tarefa com este título nesta lista'
  },
]
const descriptionRules = [
  (v: string) => !v || v.length <= 2000 || 'Máximo de 2000 caracteres',
]

watch(
  () => props.modelValue,
  (open) => {
    if (open) {
      form.title = props.task?.title ?? ''
      form.description = props.task?.description ?? ''
      form.completed = props.task?.completed ?? false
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
  emit(
    'submit',
    {
      title: form.title.trim(),
      description: form.description.trim(),
      completed: form.completed,
    },
    props.task,
  )
}

function setError(message: string | null) {
  errorMessage.value = message
  submitting.value = false
}

defineExpose({ setError })
</script>

<template>
  <v-dialog
    :model-value="props.modelValue"
    max-width="560"
    persistent
    @update:model-value="emit('update:modelValue', $event)"
  >
    <v-card rounded="lg">
      <v-card-title>{{ props.task ? 'Editar tarefa' : 'Nova tarefa' }}</v-card-title>
      <v-card-text>
        <v-alert v-if="errorMessage" type="error" variant="tonal" density="comfortable" class="mb-3">
          {{ errorMessage }}
        </v-alert>
        <v-form ref="formRef" @submit.prevent="submit" lazy-validation>
          <v-text-field
            v-model="form.title"
            label="Título"
            :rules="titleRules"
            autofocus
            counter="140"
            maxlength="140"
          />
          <v-textarea
            v-model="form.description"
            label="Descrição (opcional)"
            :rules="descriptionRules"
            counter="2000"
            maxlength="2000"
            rows="3"
            auto-grow
          />
          <v-switch
            v-if="props.task"
            v-model="form.completed"
            color="primary"
            label="Concluída"
            density="comfortable"
            hide-details
          />
        </v-form>
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" :disabled="submitting" @click="emit('update:modelValue', false)">Cancelar</v-btn>
        <v-btn color="primary" :loading="submitting" @click="submit">
          {{ props.task ? 'Salvar' : 'Adicionar' }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>
