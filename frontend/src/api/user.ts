import apiClient from './axios'

interface User {
  id?: number
  username: string
  password: string
  email: string
  role?: string
  created_at?: string
  updated_at?: string
}

interface LoginRequest {
  username: string
  password: string
}

interface LoginResponse {
  token: string
}

export const userApi = {
  register(user: User) {
    return apiClient.post<User>('/api/users/register', user) as any
  },
  login(credentials: LoginRequest) {
    return apiClient.post<LoginResponse>('/api/users/login', credentials) as any
  },
  getCurrentUser(username: string) {
    return apiClient.get<User>(`/api/users/current?username=${username}`) as any
  },
  getAllUsers() {
    return apiClient.get<User[]>('/api/users') as any
  },
  getUserById(id: number) {
    return apiClient.get<User>(`/api/users/${id}`) as any
  },
  updateUser(id: number, user: Partial<User>) {
    return apiClient.put<User>(`/api/users/${id}`, user) as any
  },
  deleteUser(id: number) {
    return apiClient.delete(`/api/users/${id}`) as any
  }
}
