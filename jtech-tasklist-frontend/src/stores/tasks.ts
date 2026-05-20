import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { taskApi } from '@/services/taskApi'
import type { CreateTaskPayload, Task, UpdateTaskPayload } from '@/types'

export const useTasksStore = defineStore('tasks', () => {
  const tasks = ref<Task[]>([])
  const loading = ref(false)
  const error = ref<string | null>(null)

  function byList(tasklistId: string | null) {
    if (!tasklistId) return [] as Task[]
    return tasks.value.filter((t) => t.tasklistId === tasklistId)
  }

  const totalActive = computed(() => tasks.value.filter((t) => !t.completed).length)
  const totalCompleted = computed(() => tasks.value.filter((t) => t.completed).length)

  function isDuplicateInList(title: string, tasklistId: string, excludeId?: string): boolean {
    const normalized = title.trim().toLowerCase()
    if (!normalized) return false
    return tasks.value.some(
      (t) =>
        t.tasklistId === tasklistId &&
        t.title.trim().toLowerCase() === normalized &&
        t.id !== excludeId,
    )
  }

  async function fetchByList(tasklistId: string) {
    loading.value = true
    error.value = null
    try {
      const fresh = await taskApi.findAll(tasklistId)
      const others = tasks.value.filter((t) => t.tasklistId !== tasklistId)
      tasks.value = [...others, ...fresh]
    } finally {
      loading.value = false
    }
  }

  async function fetchAll() {
    loading.value = true
    error.value = null
    try {
      tasks.value = await taskApi.findAll()
    } finally {
      loading.value = false
    }
  }

  async function create(payload: CreateTaskPayload) {
    if (isDuplicateInList(payload.title, payload.tasklistId)) {
      throw new Error('A task with this title already exists in this list')
    }
    const created = await taskApi.create({
      ...payload,
      title: payload.title.trim(),
      description: payload.description?.trim() || undefined,
    })
    tasks.value = [...tasks.value, created]
    return created
  }

  async function update(id: string, payload: UpdateTaskPayload) {
    if (isDuplicateInList(payload.title, payload.tasklistId, id)) {
      throw new Error('A task with this title already exists in this list')
    }
    const updated = await taskApi.update(id, {
      ...payload,
      title: payload.title.trim(),
      description: payload.description?.trim() || undefined,
    })
    tasks.value = tasks.value.map((t) => (t.id === id ? updated : t))
    return updated
  }

  async function toggle(id: string) {
    const updated = await taskApi.toggle(id)
    tasks.value = tasks.value.map((t) => (t.id === id ? updated : t))
    return updated
  }

  async function remove(id: string) {
    await taskApi.remove(id)
    tasks.value = tasks.value.filter((t) => t.id !== id)
  }

  function dropListLocally(tasklistId: string) {
    tasks.value = tasks.value.filter((t) => t.tasklistId !== tasklistId)
  }

  function reset() {
    tasks.value = []
    loading.value = false
    error.value = null
  }

  return {
    tasks,
    loading,
    error,
    totalActive,
    totalCompleted,
    byList,
    isDuplicateInList,
    fetchByList,
    fetchAll,
    create,
    update,
    toggle,
    remove,
    dropListLocally,
    reset,
  }
})
