<script setup lang="ts">
import type { Task } from '@/types'

interface Props {
  task: Task
}

defineProps<Props>()
const emit = defineEmits<{
  (e: 'toggle', task: Task): void
  (e: 'edit', task: Task): void
  (e: 'remove', task: Task): void
}>()
</script>

<template>
  <v-list-item
    rounded="lg"
    :class="['mb-2', 'task-item', { 'task-completed': task.completed }]"
  >
    <template #prepend>
      <v-checkbox-btn
        :model-value="task.completed"
        color="primary"
        :aria-label="task.completed ? 'Marcar como pendente' : 'Marcar como concluída'"
        @update:model-value="emit('toggle', task)"
      />
    </template>

    <v-list-item-title class="text-body-1 font-weight-medium">
      {{ task.title }}
    </v-list-item-title>
    <v-list-item-subtitle v-if="task.description" class="task-description">
      {{ task.description }}
    </v-list-item-subtitle>

    <template #append>
      <v-btn
        icon="mdi-pencil-outline"
        variant="text"
        size="small"
        aria-label="Editar tarefa"
        @click="emit('edit', task)"
      />
      <v-btn
        icon="mdi-trash-can-outline"
        variant="text"
        size="small"
        color="error"
        aria-label="Remover tarefa"
        @click="emit('remove', task)"
      />
    </template>
  </v-list-item>
</template>

<style scoped>
.task-completed :deep(.v-list-item-title) {
  text-decoration: line-through;
  opacity: 0.65;
}
.task-description {
  white-space: normal;
}
</style>
