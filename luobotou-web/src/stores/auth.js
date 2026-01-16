import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const showAuthModal = ref(false)
  const authMode = ref('login') // 'login' or 'register'

  function openAuthModal(mode = 'login') {
    authMode.value = mode
    showAuthModal.value = true
  }

  function closeAuthModal() {
    showAuthModal.value = false
  }

  return {
    showAuthModal,
    authMode,
    openAuthModal,
    closeAuthModal
  }
})
