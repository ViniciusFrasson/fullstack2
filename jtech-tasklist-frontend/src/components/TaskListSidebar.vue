<script setup lang="ts">
import { computed } from 'vue'
import type { TaskList } from '@/types'

interface Props {
  lists: TaskList[]
  activeId: string | null
  countByList: Record<string, number>
  loading?: boolean
}

const props = defineProps<Props>()
const emit = defineEmits<{
  (e: 'select', id: string): void
  (e: 'rename', list: TaskList): void
  (e: 'remove', list: TaskList): void
  (e: 'create'): void
}>()

const sortedLists = computed(() => [...props.lists].sort((a, b) => a.name.localeCompare(b.name)))
</script>

<template>
  <v-card flat class="pa-4 fill-height" rounded="0">
    <div class="d-flex align-center mb-3">
      <div class="text-subtitle-1 font-weight-bold flex-grow-1">Minhas listas</div>
      <v-btn icon="mdi-plus" variant="tonal" color="primary" size="small" @click="emit('create')" aria-label="Nova lista" />
    </div>

    <v-progress-linear v-if="loading" indeterminate height="2" />

    <v-empty-state
      v-if="!loading && sortedLists.length === 0"
      icon="mdi-format-list-bulleted-square"
      title="Nenhuma lista ainda"
      text="Crie sua primeira lista para começar a organizar suas tarefas."
    >
      <template #actions>
        <v-btn color="primary" prepend-icon="mdi-plus" @click="emit('create')">Nova lista</v-btn>
      </template>
    </v-empty-state>

    <v-list lines="two" density="comfortable" v-else>
      <v-list-item
        v-for="list in sortedLists"
        :key="list.id"
        :active="list.id === props.activeId"
        rounded="lg"
        @click="emit('select', list.id)"
      >
        <template #prepend>
          <v-avatar size="32" :color="list.id === props.activeId ? 'primary' : 'grey-lighten-3'">
            <v-icon size="18">mdi-format-list-checks</v-icon>
          </v-avatar>
        </template>
        <v-list-item-title class="text-truncate">{{ list.name }}</v-list-item-title>
        <v-list-item-subtitle>
          {{ props.countByList[list.id] ?? 0 }} tarefa(s)
        </v-list-item-subtitle>
        <template #append>
          <v-menu>
            <template #activator="{ props: menuProps }">
              <v-btn
                v-bind="menuProps"
                icon="mdi-dots-vertical"
                variant="text"
                size="small"
                aria-label="Ações"
                @click.stop
              />
            </template>
            <v-list density="compact">
              <v-list-item @click="emit('rename', list)">
                <template #prepend><v-icon>mdi-pencil-outline</v-icon></template>
                <v-list-item-title>Renomear</v-list-item-title>
              </v-list-item>
              <v-list-item @click="emit('remove', list)">
                <template #prepend><v-icon color="error">mdi-trash-can-outline</v-icon></template>
                <v-list-item-title class="text-error">Excluir</v-list-item-title>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>
      </v-list-item>
    </v-list>
  </v-card>
</template>
