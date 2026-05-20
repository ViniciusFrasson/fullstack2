<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useTaskListsStore } from '@/stores/taskLists'
import { useTasksStore } from '@/stores/tasks'
import { asApiErrorMessage } from '@/services/http'
import type { Task, TaskList } from '@/types'
import TaskListSidebar from '@/components/TaskListSidebar.vue'
import TaskItem from '@/components/TaskItem.vue'
import TaskListFormDialog from '@/components/TaskListFormDialog.vue'
import TaskFormDialog from '@/components/TaskFormDialog.vue'
import ConfirmDialog from '@/components/ConfirmDialog.vue'

const auth = useAuthStore()
const router = useRouter()
const listsStore = useTaskListsStore()
const tasksStore = useTasksStore()

const drawer = ref(true)

const listDialogOpen = ref(false)
const listDialogEditing = ref<TaskList | null>(null)
const listDialogRef = ref<InstanceType<typeof TaskListFormDialog>>()

const taskDialogOpen = ref(false)
const taskDialogEditing = ref<Task | null>(null)
const taskDialogRef = ref<InstanceType<typeof TaskFormDialog>>()

const deleteListDialogRef = ref<InstanceType<typeof ConfirmDialog>>()
const listToDelete = ref<TaskList | null>(null)
const cascadeWarning = ref(false)

const deleteTaskDialogRef = ref<InstanceType<typeof ConfirmDialog>>()
const taskToDelete = ref<Task | null>(null)

const filter = ref<'all' | 'pending' | 'completed'>('all')

const snackbar = ref<{ open: boolean; color: string; message: string }>({
  open: false,
  color: 'success',
  message: '',
})

function flash(message: string, color = 'success') {
  snackbar.value = { open: true, color, message }
}

const tasksForActive = computed(() => tasksStore.byList(listsStore.activeId))
const filteredTasks = computed(() => {
  const list = tasksForActive.value
  if (filter.value === 'pending') return list.filter((t) => !t.completed)
  if (filter.value === 'completed') return list.filter((t) => t.completed)
  return list
})
const pendingCount = computed(() => tasksForActive.value.filter((t) => !t.completed).length)
const completedCount = computed(() => tasksForActive.value.filter((t) => t.completed).length)

const countByList = computed<Record<string, number>>(() => {
  const acc: Record<string, number> = {}
  for (const t of tasksStore.tasks) {
    acc[t.tasklistId] = (acc[t.tasklistId] ?? 0) + 1
  }
  return acc
})

onMounted(async () => {
  try {
    await listsStore.fetchAll()
    await tasksStore.fetchAll()
  } catch (err) {
    flash(asApiErrorMessage(err, 'Falha ao carregar dados'), 'error')
  }
})

async function onSelectList(id: string) {
  listsStore.select(id)
}

function openNewList() {
  listDialogEditing.value = null
  listDialogOpen.value = true
}

function openRenameList(list: TaskList) {
  listDialogEditing.value = list
  listDialogOpen.value = true
}

async function onSubmitList(name: string, list?: TaskList | null) {
  try {
    if (list) {
      await listsStore.rename(list.id, name)
      flash('Lista renomeada com sucesso')
    } else {
      await listsStore.create(name)
      flash('Lista criada com sucesso')
    }
    listDialogOpen.value = false
  } catch (err) {
    listDialogRef.value?.setError(asApiErrorMessage(err, 'Não foi possível salvar a lista'))
  }
}

function openDeleteList(list: TaskList) {
  listToDelete.value = list
  cascadeWarning.value = (countByList.value[list.id] ?? 0) > 0
  deleteListDialogRef.value?.show()
}

async function confirmDeleteList() {
  const list = listToDelete.value
  if (!list) return
  try {
    await listsStore.remove(list.id, cascadeWarning.value)
    tasksStore.dropListLocally(list.id)
    flash('Lista excluída com sucesso')
  } catch (err) {
    flash(asApiErrorMessage(err, 'Não foi possível excluir a lista'), 'error')
  } finally {
    deleteListDialogRef.value?.hide()
    listToDelete.value = null
  }
}

function openNewTask() {
  if (!listsStore.activeId) return
  taskDialogEditing.value = null
  taskDialogOpen.value = true
}

function openEditTask(task: Task) {
  taskDialogEditing.value = task
  taskDialogOpen.value = true
}

async function onSubmitTask(
  payload: { title: string; description: string; completed: boolean },
  task?: Task | null,
) {
  if (!listsStore.activeId) return
  try {
    if (task) {
      await tasksStore.update(task.id, {
        title: payload.title,
        description: payload.description,
        completed: payload.completed,
        tasklistId: task.tasklistId,
      })
      flash('Tarefa atualizada')
    } else {
      await tasksStore.create({
        title: payload.title,
        description: payload.description,
        completed: false,
        tasklistId: listsStore.activeId,
      })
      flash('Tarefa criada')
    }
    taskDialogOpen.value = false
  } catch (err) {
    taskDialogRef.value?.setError(asApiErrorMessage(err, 'Não foi possível salvar a tarefa'))
  }
}

async function onToggle(task: Task) {
  try {
    await tasksStore.toggle(task.id)
  } catch (err) {
    flash(asApiErrorMessage(err, 'Falha ao atualizar status'), 'error')
  }
}

function openDeleteTask(task: Task) {
  taskToDelete.value = task
  deleteTaskDialogRef.value?.show()
}

async function confirmDeleteTask() {
  const task = taskToDelete.value
  if (!task) return
  try {
    await tasksStore.remove(task.id)
    flash('Tarefa excluída')
  } catch (err) {
    flash(asApiErrorMessage(err, 'Falha ao remover tarefa'), 'error')
  } finally {
    deleteTaskDialogRef.value?.hide()
    taskToDelete.value = null
  }
}

async function logout() {
  await auth.logout()
  listsStore.reset()
  tasksStore.reset()
  router.push({ name: 'login' })
}
</script>

<template>
  <v-app-bar color="primary" density="comfortable" elevation="2">
    <v-app-bar-nav-icon @click="drawer = !drawer" aria-label="Alternar menu" />
    <v-toolbar-title class="font-weight-bold">JTech TaskList</v-toolbar-title>
    <v-spacer />
    <v-menu>
      <template #activator="{ props: menuProps }">
        <v-btn v-bind="menuProps" variant="text" class="text-white">
          <v-icon class="mr-1">mdi-account-circle-outline</v-icon>
          {{ auth.user?.name ?? auth.user?.email ?? 'Usuário' }}
        </v-btn>
      </template>
      <v-list density="compact">
        <v-list-item disabled>
          <v-list-item-title>{{ auth.user?.email }}</v-list-item-title>
        </v-list-item>
        <v-divider />
        <v-list-item @click="logout">
          <template #prepend><v-icon>mdi-logout</v-icon></template>
          <v-list-item-title>Sair</v-list-item-title>
        </v-list-item>
      </v-list>
    </v-menu>
  </v-app-bar>

  <v-navigation-drawer v-model="drawer" location="start" width="320" permanent>
    <TaskListSidebar
      :lists="listsStore.lists"
      :active-id="listsStore.activeId"
      :count-by-list="countByList"
      :loading="listsStore.loading"
      @select="onSelectList"
      @create="openNewList"
      @rename="openRenameList"
      @remove="openDeleteList"
    />
  </v-navigation-drawer>

  <v-container fluid class="pa-6 dashboard-container">
    <v-empty-state
      v-if="!listsStore.loading && !listsStore.activeList"
      icon="mdi-clipboard-check-outline"
      title="Crie sua primeira lista"
      text="Organize suas tarefas em grupos (Trabalho, Estudos, Pessoal...)"
    >
      <template #actions>
        <v-btn color="primary" prepend-icon="mdi-plus" @click="openNewList">Nova lista</v-btn>
      </template>
    </v-empty-state>

    <div v-else>
      <div class="d-flex align-center mb-4 flex-wrap gap-2">
        <div>
          <div class="text-h5 font-weight-bold">{{ listsStore.activeList?.name }}</div>
          <div class="text-body-2 text-medium-emphasis">
            {{ pendingCount }} pendente(s) · {{ completedCount }} concluída(s)
          </div>
        </div>
        <v-spacer />
        <v-btn-toggle
          v-model="filter"
          divided
          density="comfortable"
          color="primary"
          mandatory
        >
          <v-btn value="all">Todas</v-btn>
          <v-btn value="pending">Pendentes</v-btn>
          <v-btn value="completed">Concluídas</v-btn>
        </v-btn-toggle>
        <v-btn color="primary" prepend-icon="mdi-plus" class="ml-3" @click="openNewTask">
          Nova tarefa
        </v-btn>
      </div>

      <v-card variant="flat" rounded="lg" class="pa-2">
        <v-progress-linear v-if="tasksStore.loading" indeterminate height="2" />
        <v-list lines="two">
          <v-empty-state
            v-if="filteredTasks.length === 0"
            icon="mdi-checkbox-marked-circle-outline"
            title="Nada por aqui"
            text="Adicione uma nova tarefa para começar."
          />
          <TaskItem
            v-for="task in filteredTasks"
            :key="task.id"
            :task="task"
            @toggle="onToggle"
            @edit="openEditTask"
            @remove="openDeleteTask"
          />
        </v-list>
      </v-card>
    </div>
  </v-container>

  <TaskListFormDialog
    ref="listDialogRef"
    v-model="listDialogOpen"
    :list="listDialogEditing"
    :is-duplicate="listsStore.isDuplicate"
    @submit="onSubmitList"
  />

  <TaskFormDialog
    ref="taskDialogRef"
    v-model="taskDialogOpen"
    :task="taskDialogEditing"
    :tasklist-id="listsStore.activeId"
    :is-duplicate="tasksStore.isDuplicateInList"
    @submit="onSubmitTask"
  />

  <ConfirmDialog
    ref="deleteListDialogRef"
    title="Excluir lista"
    :message="cascadeWarning
      ? 'Esta lista possui tarefas. Confirmando, todas as tarefas dela serão removidas.'
      : 'Tem certeza que deseja excluir esta lista?'"
    confirm-label="Excluir"
    destructive
    @confirm="confirmDeleteList"
  />

  <ConfirmDialog
    ref="deleteTaskDialogRef"
    title="Remover tarefa"
    message="Tem certeza que deseja remover esta tarefa?"
    confirm-label="Remover"
    destructive
    @confirm="confirmDeleteTask"
  />

  <v-snackbar
    v-model="snackbar.open"
    :color="snackbar.color"
    :timeout="3000"
    location="top right"
  >
    {{ snackbar.message }}
  </v-snackbar>
</template>

<style scoped>
.dashboard-container {
  min-height: calc(100vh - 64px);
}
.gap-2 {
  gap: 0.5rem;
}
</style>
