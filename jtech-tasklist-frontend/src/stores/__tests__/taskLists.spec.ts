import { beforeEach, describe, expect, it, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useTaskListsStore } from '../taskLists'

vi.mock('@/services/taskListApi', () => ({
  taskListApi: {
    findAll: vi.fn(),
    create: vi.fn(),
    rename: vi.fn(),
    remove: vi.fn(),
  },
}))

import { taskListApi } from '@/services/taskListApi'

describe('useTaskListsStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('fetchAll populates lists and auto-selects the first one', async () => {
    ;(taskListApi.findAll as ReturnType<typeof vi.fn>).mockResolvedValue([
      { id: '1', name: 'Trabalho' },
      { id: '2', name: 'Estudos' },
    ])
    const store = useTaskListsStore()
    await store.fetchAll()
    expect(store.lists).toHaveLength(2)
    expect(store.activeId).toBe('1')
  })

  it('blocks duplicate name on create (case-insensitive)', async () => {
    const store = useTaskListsStore()
    store.lists = [{ id: 'a', name: 'Trabalho' }]
    await expect(store.create('  trabalho ')).rejects.toThrow(/already a list/i)
    expect(taskListApi.create).not.toHaveBeenCalled()
  })

  it('blocks duplicate name on rename, except for the same id', async () => {
    const store = useTaskListsStore()
    store.lists = [
      { id: 'a', name: 'Trabalho' },
      { id: 'b', name: 'Estudos' },
    ]
    await expect(store.rename('a', 'estudos')).rejects.toThrow(/already a list/i)
    ;(taskListApi.rename as ReturnType<typeof vi.fn>).mockResolvedValue({ id: 'a', name: 'TRABALHO' })
    const result = await store.rename('a', 'TRABALHO')
    expect(result.name).toBe('TRABALHO')
  })

  it('remove clears activeId when removing the active list', async () => {
    const store = useTaskListsStore()
    store.lists = [
      { id: 'a', name: 'A' },
      { id: 'b', name: 'B' },
    ]
    store.activeId = 'a'
    ;(taskListApi.remove as ReturnType<typeof vi.fn>).mockResolvedValue(undefined)
    await store.remove('a', false)
    expect(store.lists).toHaveLength(1)
    expect(store.activeId).toBe('b')
  })
})
