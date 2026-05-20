import { beforeEach, describe, expect, it, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useTasksStore } from '../tasks'

vi.mock('@/services/taskApi', () => ({
  taskApi: {
    findAll: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    toggle: vi.fn(),
    remove: vi.fn(),
  },
}))

import { taskApi } from '@/services/taskApi'

describe('useTasksStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('blocks duplicate title within the same list', async () => {
    const store = useTasksStore()
    store.tasks = [
      { id: '1', title: 'Estudar', completed: false, tasklistId: 'L1' },
    ]
    await expect(
      store.create({ title: ' estudar ', tasklistId: 'L1' }),
    ).rejects.toThrow(/already exists/i)
    expect(taskApi.create).not.toHaveBeenCalled()
  })

  it('toggle updates the task in-place', async () => {
    const store = useTasksStore()
    store.tasks = [{ id: '1', title: 'A', completed: false, tasklistId: 'L1' }]
    ;(taskApi.toggle as ReturnType<typeof vi.fn>).mockResolvedValue({
      id: '1',
      title: 'A',
      completed: true,
      tasklistId: 'L1',
    })
    await store.toggle('1')
    expect(store.tasks[0].completed).toBe(true)
  })

  it('dropListLocally removes only tasks of the given list', () => {
    const store = useTasksStore()
    store.tasks = [
      { id: '1', title: 'A', completed: false, tasklistId: 'L1' },
      { id: '2', title: 'B', completed: false, tasklistId: 'L2' },
    ]
    store.dropListLocally('L1')
    expect(store.tasks).toHaveLength(1)
    expect(store.tasks[0].tasklistId).toBe('L2')
  })

  it('byList returns only matching tasks', () => {
    const store = useTasksStore()
    store.tasks = [
      { id: '1', title: 'A', completed: false, tasklistId: 'L1' },
      { id: '2', title: 'B', completed: true, tasklistId: 'L2' },
    ]
    expect(store.byList('L1')).toHaveLength(1)
    expect(store.byList(null)).toEqual([])
  })
})
