import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authService } from '@/services/authService'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('auth_token'))
  const username = ref<string | null>(localStorage.getItem('auth_username'))

  async function login(usernameInput: string, password: string) {
    const data = await authService.login(usernameInput, password)
    token.value = data.token
    username.value = data.username
    localStorage.setItem('auth_token', data.token)
    localStorage.setItem('auth_username', data.username)
  }

  function logout() {
    token.value = null
    username.value = null
    localStorage.removeItem('auth_token')
    localStorage.removeItem('auth_username')
  }

  return { token, username, login, logout }
})
