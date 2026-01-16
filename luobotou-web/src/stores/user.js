import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getUserInfo, refreshToken, logout as logoutApi } from '../api/auth'
import { getAvatarBlob } from '../api/upload'

export const useUserStore = defineStore('user', () => {
  const token = ref('')
  const refreshToken = ref('')
  const userInfo = ref(null)
  const avatarBlobUrl = ref('')  // 缓存头像的 Blob URL

  const isLoggedIn = computed(() => !!token.value)

  async function login(username, password) {
    const response = await loginApi(username, password)
    token.value = response.token
    userInfo.value = {
      id: response.userId,
      username: response.username,
      nickname: response.nickname,
      avatar: response.avatar
    }
    // 登录成功后加载头像
    await loadAvatar()
    return response
  }

  async function refreshAccessToken() {
    try {
      const response = await refreshToken(refreshToken.value)
      token.value = response.token
      return response
    } catch (error) {
      logout()
      throw error
    }
  }

  async function register(data) {
    await registerApi(data)
  }

  async function fetchUserInfo() {
    if (!token.value) return
    const info = await getUserInfo()
    userInfo.value = info
    // 加载头像
    await loadAvatar()
  }

  // 加载头像的 Blob URL
  async function loadAvatar() {
    // 清除旧的 Blob URL
    if (avatarBlobUrl.value) {
      URL.revokeObjectURL(avatarBlobUrl.value)
      avatarBlobUrl.value = ''
    }

    const avatar = userInfo.value?.avatar
    if (!avatar) return
    
    // 如果是外部链接，直接使用
    if (avatar.startsWith('http')) {
      avatarBlobUrl.value = avatar
      return
    }

    try {
      // 从路径中提取文件名
      const filename = avatar.split('/').pop()
      // 获取图片 Blob
      const blob = await getAvatarBlob(filename)
      // 创建 Blob URL
      avatarBlobUrl.value = URL.createObjectURL(blob)
    } catch (error) {
      console.error('加载头像失败:', error)
    }
  }

  async function logout() {
    try {
      await logoutApi()
    } catch (error) {
      console.error('Logout error:', error)
    } finally {
      // 清除 Blob URL
      if (avatarBlobUrl.value) {
        URL.revokeObjectURL(avatarBlobUrl.value)
      }
      token.value = ''
      refreshToken.value = ''
      userInfo.value = null
      avatarBlobUrl.value = ''
    }
  }

  return {
    token,
    refreshToken,
    userInfo,
    avatarBlobUrl,
    isLoggedIn,
    login,
    refreshAccessToken,
    register,
    fetchUserInfo,
    loadAvatar,
    logout
  }
}, {
  persist: {
    key: 'user-store',
    storage: localStorage,
    paths: ['token', 'refreshToken', 'userInfo']
  }
})
