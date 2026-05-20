import { http } from './http'
import type { CreateTaskPayload, Task, UpdateTaskPayload } from '@/types'

export const taskApi = {
  async findAll(tasklistId?: string): Promise<Task[]> {
    const { data } = await http.get<Task[]>('/tasks', {
      params: tasklistId ? { tasklistId } : {},
    })
    return data
  },
  async create(payload: CreateTaskPayload): Promise<Task> {
    const { data } = await http.post<Task>('/tasks', payload)
    return data
  },
  async update(id: string, payload: UpdateTaskPayload): Promise<Task> {
    const { data } = await http.put<Task>(`/tasks/${id}`, payload)
    return data
  },
  async toggle(id: string): Promise<Task> {
    const { data } = await http.patch<Task>(`/tasks/${id}/toggle`)
    return data
  },
  async remove(id: string): Promise<void> {
    await http.delete(`/tasks/${id}`)
  },
}
