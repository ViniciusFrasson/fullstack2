import { http } from './http'
import type { CreateTaskListPayload, TaskList } from '@/types'

export const taskListApi = {
  async findAll(): Promise<TaskList[]> {
    const { data } = await http.get<TaskList[]>('/tasklists')
    return data
  },
  async create(payload: CreateTaskListPayload): Promise<TaskList> {
    const { data } = await http.post<TaskList>('/tasklists', payload)
    return data
  },
  async rename(id: string, name: string): Promise<TaskList> {
    const { data } = await http.put<TaskList>(`/tasklists/${id}`, { name })
    return data
  },
  async remove(id: string, cascade = false): Promise<void> {
    await http.delete(`/tasklists/${id}`, { params: { cascade } })
  },
}
