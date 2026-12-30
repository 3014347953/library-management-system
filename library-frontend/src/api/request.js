import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { getToken, clearAuth } from '../stores/auth'

const service = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

// 请求拦截：附加 Token
service.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截：统一处理后端 {code, message, data} 与 401/403
service.interceptors.response.use(
  (response) => {
    const res = response.data
    // 文件下载等非标准返回直接放行
    if (res instanceof Blob) return response
    if (res.code !== undefined && res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  (error) => {
    if (error.response) {
      const { status, data } = error.response
      const msg = (data && data.message) || ''
      if (status === 401) {
        ElMessage.error(msg || '登录已过期，请重新登录')
        clearAuth()
        router.push('/login')
      } else if (status === 403) {
        ElMessage.error(msg || '无权限访问')
      } else {
        ElMessage.error(msg || '请求失败 (' + status + ')')
      }
    } else {
      ElMessage.error('网络异常，请检查后端是否启动')
    }
    return Promise.reject(error)
  }
)

export default service
