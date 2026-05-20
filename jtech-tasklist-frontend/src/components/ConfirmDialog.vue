<script setup lang="ts">
import { ref } from 'vue'

interface Props {
  title: string
  message: string
  confirmLabel?: string
  cancelLabel?: string
  destructive?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  confirmLabel: 'Confirmar',
  cancelLabel: 'Cancelar',
  destructive: false,
})

const emit = defineEmits<{
  (e: 'confirm'): void
  (e: 'cancel'): void
}>()

const open = ref(false)
const loading = ref(false)

function show() {
  open.value = true
}

function hide() {
  open.value = false
  loading.value = false
}

async function onConfirm() {
  loading.value = true
  emit('confirm')
}

function onCancel() {
  hide()
  emit('cancel')
}

defineExpose({ show, hide, loading })
</script>

<template>
  <v-dialog v-model="open" max-width="440" persistent>
    <v-card rounded="lg">
      <v-card-title class="d-flex align-center">
        <v-icon :color="props.destructive ? 'error' : 'primary'" class="mr-2">
          {{ props.destructive ? 'mdi-alert-circle-outline' : 'mdi-help-circle-outline' }}
        </v-icon>
        {{ props.title }}
      </v-card-title>
      <v-card-text>{{ props.message }}</v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" :disabled="loading" @click="onCancel">{{ props.cancelLabel }}</v-btn>
        <v-btn
          :color="props.destructive ? 'error' : 'primary'"
          :loading="loading"
          @click="onConfirm"
        >
          {{ props.confirmLabel }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>
