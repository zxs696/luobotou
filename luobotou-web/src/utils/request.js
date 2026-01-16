import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
})

let isRefreshing = false
let refreshSubscribers = []

function subscribeTokenRefresh(cb) {
  refreshSubscribers.push(cb)
}

function onRefreshed(token) {
  refreshSubscribers.forEach(cb => cb(token))
  refreshSubscribers = []
}

request.interceptors.request.use(
  config => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    // 如果是 blob类型，直接返回
    if (response.config.responseType === 'blob') {
      return response.data
    }
    
    const res = response.data
    if (res.code !== 200) {
      // 不在这里显示错误，由组件层面处理
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res.data
  },
  async error => {
    const originalRequest = error.config
    
    if (error.response && error.response.status === 401 && !originalRequest._retry) {
      if (originalRequest.url.includes('/api/auth/refresh')) {
        const userStore = useUserStore()
        userStore.logout()
        ElMessage.error('登录已过期，请重新登录')
        window.location.href = '/'
        return Promise.reject(error)
      }

      if (!isRefreshing) {
        isRefreshing = true
        originalRequest._retry = true
        
        try {
          const userStore = useUserStore()
          await userStore.refreshAccessToken()
          isRefreshing = false
          onRefreshed(userStore.token)
          
          originalRequest.headers.Authorization = `Bearer ${userStore.token}`
          return request(originalRequest)
        } catch (refreshError) {
          isRefreshing = false
          const userStore = useUserStore()
          userStore.logout()
          ElMessage.error('登录已过期，请重新登录')
          window.location.href = '/'
          return Promise.reject(refreshError)
        }
      } else {
        return new Promise((resolve) => {
          subscribeTokenRefresh(token => {
            originalRequest.headers.Authorization = `Bearer ${token}`
            resolve(request(originalRequest))
          })
        })
      }
    }
    
    // 不在这里显示网络错误，由组件层面处理
    return Promise.reject(error)
  }
)

export default request
