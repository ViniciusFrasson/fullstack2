import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { taskListApi } from '@/services/taskListApi'
import type { TaskList } from '@/types'

export const useTaskListsStore = defineStore(
  'taskLists',
  () => {
    const lists = ref<TaskList[]>([])
    const activeId = ref<string | null>(null)
    const loading = ref(false)
    const error = ref<string | null>(null)

    const activeList = computed(() => lists.value.find((l) => l.id === activeId.value) ?? null)
    const totalLists = computed(() => lists.value.length)

    function isDuplicate(name: string, excludeId?: string): boolean {
      const normalized = name.trim().toLowerCase()
      if (!normalized) return false
      return lists.value.some(
        (l) => l.name.trim().toLowerCase() === normalized && l.id !== excludeId,
      )
    }

    async function fetchAll() {
      loading.value = true
      error.value = null
      try {
        lists.value = await taskListApi.findAll()
        if (activeId.value && !lists.value.some((l) => l.id === activeId.value)) {
          activeId.value = lists.value[0]?.id ?? null
        }
        if (!activeId.value && lists.value.length > 0) {
          activeId.value = lists.value[0].id
        }
      } finally {
        loading.value = false
      }
    }

    async function create(name: string) {
      if (isDuplicate(name)) {
        throw new Error('There is already a list with this name')
      }
      const created = await taskListApi.create({ name: name.trim() })
      lists.value = [...lists.value, created]
      activeId.value = created.id
      return created
    }

    async function rename(id: string, name: string) {
      if (isDuplicate(name, id)) {
        throw new Error('There is already a list with this name')
      }
      const updated = await taskListApi.rename(id, name.trim())
      lists.value = lists.value.map((l) => (l.id === id ? updated : l))
      return updated
    }

    async function remove(id: string, cascade = false) {
      await taskListApi.remove(id, cascade)
      lists.value = lists.value.filter((l) => l.id !== id)
      if (activeId.value === id) {
        activeId.value = lists.value[0]?.id ?? null
      }
    }

    function select(id: string | null) {
      activeId.value = id
    }

    function reset() {
      lists.value = []
      activeId.value = null
      loading.value = false
      error.value = null
    }

    return {
      lists,
      activeId,
      activeList,
      totalLists,
      loading,
      error,
      isDuplicate,
      fetchAll,
      create,
      rename,
      remove,
      select,
      reset,
    }
  },
  {
    persist: {
      key: 'jtech-tasklist:lists',
      pick: ['activeId'],
    },
  },
)
