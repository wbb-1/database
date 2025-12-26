import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: '',
  timeout: 30000
})

api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    if (error.response) {
      const { status, data } = error.response
      const url = error.config?.url || ''
      
      if (status === 401) {
        // 对于某些已知的可能未实现的API，不触发登录跳转
        const apiWhitelist = [
          '/api/assignments',
          '/api/enrollments',
          '/api/users/profile',
          '/api/users/change-password',
          '/api/users/me',
          '/api/statistics',
          '/api/users',
          '/api/courses',
          '/api/teachers',
          '/api/admin',
          '/api/discussions',
          '/api/files'
        ]
        
        const isWhitelistedAPI = apiWhitelist.some(pattern => url.includes(pattern))
        
        if (!isWhitelistedAPI) {
          // 只有不在白名单中的API才可能触发登录跳转
          const errorMessage = data?.message || ''
          if (errorMessage.includes('登录') || errorMessage.includes('token') || errorMessage.includes('认证')) {
            if (!window.location.pathname.includes('/login')) {
              localStorage.removeItem('token')
              localStorage.removeItem('user')
              ElMessage.error('登录已过期，请重新登录')
              setTimeout(() => {
                window.location.href = '/login'
              }, 1500)
            }
          }
        } else {
          // 白名单中的API只记录日志，不跳转登录
          console.warn('API暂未实现或需要后端支持:', url)
        }
      } else if (status === 403) {
        ElMessage.warning('暂无权限执行此操作')
      } else if (status === 404) {
        console.warn('API接口不存在:', url)
      } else if (status >= 500) {
        ElMessage.error('服务器错误，请稍后重试')
      } else {
        ElMessage.error(data?.message || '请求失败')
      }
    } else {
      // 网络错误，但不跳转登录
      console.warn('网络请求失败:', error.config?.url)
    }
    return Promise.reject(error)
  }
)

export default api
