import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUiStore = defineStore('bvUi', () => {
  const toastOpen = ref(false)
  const toastMessage = ref('')
  const toastColor = ref('success')
  const darkMode = ref(localStorage.getItem('bv_theme') === 'dark')

  function notify(msg, color = 'success') {
    toastMessage.value = msg
    toastColor.value = color
    toastOpen.value = true
  }

  const success = (msg) => notify(msg, 'success')
  const info = (msg) => notify(msg, 'info')
  const error = (err) => {
    const data = err?.response?.data
    const msg =
      typeof err === 'string'
        ? err
        : (typeof data === 'object' && data?.message) ||
          (typeof data === 'string' && data.trim()) ||
          err?.message ||
          'Something went wrong. Please try again.'
    notify(msg, 'error')
  }

  function toggleTheme(vuetifyTheme) {
    darkMode.value = !darkMode.value
    localStorage.setItem('bv_theme', darkMode.value ? 'dark' : 'light')
    vuetifyTheme.global.name.value = darkMode.value ? 'bookverseDark' : 'bookverseLight'
  }

  return { toastOpen, toastMessage, toastColor, darkMode, success, info, error, toggleTheme }
})
