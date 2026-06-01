import axios, { AxiosError } from 'axios'
import type { 
  LoginRequest, LoginResponse, RegisterRequest, UpdateUserRequest, 
  User, PageResponse, DashboardStats, ApiError 
} from '../types'

const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api/v1'

const api = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
})

// Attach JWT token to every request
api.interceptors.request.use((config) => {
  const stored = localStorage.getItem('xebia_auth')
  if (stored) {
    const auth = JSON.parse(stored)
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})

// Handle 401 responses by clearing auth
api.interceptors.response.use(
  (res) => res,
  (error: AxiosError<ApiError>) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('xebia_auth')
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

// Auth
export const authApi = {
  login: (data: LoginRequest) => 
    api.post<LoginResponse>('/auth/login', data).then(r => r.data),
}

// Users
export const usersApi = {
  register: (data: RegisterRequest, profilePicture?: File) => {
    const formData = new FormData()
    formData.append('name', data.name)
    formData.append('email', data.email)
    formData.append('contact', data.contact)
    formData.append('password', data.password)
    formData.append('confirmPassword', data.confirmPassword)
    formData.append('role', data.role)
    if (profilePicture) {
      formData.append('profilePicture', profilePicture)
    }
    return api.post<User>('/users/register', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }).then(r => r.data)
  },

  getAll: (params: {
    page?: number
    size?: number
    search?: string
    role?: string
    status?: string
  }) => api.get<PageResponse<User>>('/users', { params }).then(r => r.data),

  getById: (id: number) => 
    api.get<User>(`/users/${id}`).then(r => r.data),

  update: (id: number, data: UpdateUserRequest) => 
    api.put<User>(`/users/${id}`, data).then(r => r.data),

  toggleStatus: (id: number) => 
    api.patch<User>(`/users/${id}/toggle-status`).then(r => r.data),

  delete: (id: number) => 
    api.delete(`/users/${id}`).then(r => r.data),

  getStats: () => 
    api.get<DashboardStats>('/users/stats').then(r => r.data),
}

export { api }
export type { AxiosError }
