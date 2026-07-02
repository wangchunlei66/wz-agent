import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

const TOKEN_KEY = 'wz_agent_token'
const USERNAME_KEY = 'wz_agent_username'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem(TOKEN_KEY) || sessionStorage.getItem(TOKEN_KEY))
  const username = ref<string | null>(localStorage.getItem(USERNAME_KEY) || sessionStorage.getItem(USERNAME_KEY))

  const isLoggedIn = computed(() => !!token.value)

  function setAuth(newToken: string, newUsername: string, remember: boolean) {
    token.value = newToken
    username.value = newUsername
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USERNAME_KEY)
    sessionStorage.removeItem(TOKEN_KEY)
    sessionStorage.removeItem(USERNAME_KEY)
    const storage = remember ? localStorage : sessionStorage
    storage.setItem(TOKEN_KEY, newToken)
    storage.setItem(USERNAME_KEY, newUsername)
  }

  function logout() {
    token.value = null
    username.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USERNAME_KEY)
    sessionStorage.removeItem(TOKEN_KEY)
    sessionStorage.removeItem(USERNAME_KEY)
  }

  return { token, username, isLoggedIn, setAuth, logout }
})
