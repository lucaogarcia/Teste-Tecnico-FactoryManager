import axios from 'axios'

interface LoginResponse {
  token: string
  username: string
}

const authApi = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' }
})

export const authService = {
  login(username: string, password: string): Promise<LoginResponse> {
    return authApi.post<LoginResponse>('/auth/login', { username, password }).then(r => r.data)
  },

  register(username: string, password: string): Promise<LoginResponse> {
    return authApi.post<LoginResponse>('/auth/register', { username, password }).then(r => r.data)
  }
}
