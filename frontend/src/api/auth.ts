import request from '@/utils/request'

export interface AuthResult {
  token: string
  username: string
}

export function login(username: string, password: string) {
  return request.post<{ data: AuthResult }>('/auth/login', { username, password })
}

export function register(username: string, password: string) {
  return request.post<{ data: AuthResult }>('/auth/register', { username, password })
}
