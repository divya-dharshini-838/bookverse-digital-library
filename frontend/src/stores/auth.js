import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import api from '@/api/client'

export const useAuthStore = defineStore('bvAuth', () => {
  const token = ref(localStorage.getItem('bv_token') || '')
  const user = ref(JSON.parse(localStorage.getItem('bv_user') || 'null'))

  const isAuthenticated = computed(() => Boolean(token.value && user.value))
  const role = computed(() => user.value?.role || '')
  const isAdmin = computed(() => role.value === 'ADMIN')
  const isLibrarian = computed(() => role.value === 'LIBRARIAN')
  const isStaff = computed(() => role.value === 'ADMIN' || role.value === 'LIBRARIAN')
  const isStudent = computed(() => role.value === 'STUDENT')
  const isFaculty = computed(() => role.value === 'FACULTY')

  async function login(email, password) {
    const { data } = await api.post('/auth/login', { email, password })
    token.value = data.token
    user.value = data.user
    localStorage.setItem('bv_token', data.token)
    localStorage.setItem('bv_user', JSON.stringify(data.user))
    return data.user
  }

  async function register(payload) {
    const { data } = await api.post('/auth/register', payload)
    return data
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('bv_token')
    localStorage.removeItem('bv_user')
  }

  return { token, user, role, isAuthenticated, isAdmin, isLibrarian, isStaff, isStudent, isFaculty, login, register, logout }
})
