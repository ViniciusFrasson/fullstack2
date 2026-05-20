export interface User {
  id: string
  name: string
  email: string
  createdAt?: string
}

export interface AuthSession {
  userId: string
  name: string
  email: string
  tokenType: string
  accessToken: string
  refreshToken: string
  accessTokenExpiresAt: string
  refreshTokenExpiresAt: string
}

export interface TaskList {
  id: string
  name: string
  ownerId?: string
  createdAt?: string
  updatedAt?: string
}

export interface Task {
  id: string
  title: string
  description?: string | null
  completed: boolean
  tasklistId: string
  createdAt?: string
  updatedAt?: string
}

export interface CreateTaskListPayload {
  name: string
}

export interface CreateTaskPayload {
  title: string
  description?: string
  completed?: boolean
  tasklistId: string
}

export interface UpdateTaskPayload {
  title: string
  description?: string
  completed: boolean
  tasklistId: string
}

export interface RegisterPayload {
  name: string
  email: string
  password: string
}

export interface LoginPayload {
  email: string
  password: string
}

export interface ApiError {
  status: string
  timestamp: string
  message: string
  debugMessage?: string
  subErrors?: Array<{ field: string; message: string; rejectedValue?: unknown }>
}
