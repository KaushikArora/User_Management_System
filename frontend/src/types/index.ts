export type UserRole = 'ADMIN' | 'USER'
export type UserStatus = 'ACTIVE' | 'DISABLED'

export interface User {
  id: number
  name: string
  email: string
  contact: string
  profilePictureUrl: string | null
  role: UserRole
  status: UserStatus
  createdAt: string
  updatedAt: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface LoginResponse {
  token: string
  tokenType: string
  userId: number
  name: string
  email: string
  role: UserRole
  profilePictureUrl: string | null
}

export interface RegisterRequest {
  name: string
  email: string
  contact: string
  password: string
  confirmPassword: string
  role: UserRole
}

export interface UpdateUserRequest {
  name?: string
  email?: string
  contact?: string
  role?: UserRole
}

export interface ApiError {
  status: number
  error: string
  message: string
  path: string
  timestamp: string
  validationErrors?: Record<string, string>
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}

export interface DashboardStats {
  totalUsers: number
  activeUsers: number
  disabledUsers: number
  adminUsers: number
  normalUsers: number
}

export interface AuthUser {
  token: string
  userId: number
  name: string
  email: string
  role: UserRole
  profilePictureUrl: string | null
}
