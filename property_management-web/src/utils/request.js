import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 15000
})

service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => Promise.reject(error)
)

service.interceptors.response.use(
  response => {
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res.code !== 0 && res.code !== 200) {
      ElMessage({ message: res.msg || '请求失败', type: 'error', duration: 5000 })
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res
  },
  error => {
    const resp = error.response
    if (resp && resp.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('perms')
      // 会话失效统一回到登录页，并带回原访问地址
      if (window.location.pathname !== '/login') {
        const redirect = encodeURIComponent(window.location.pathname + window.location.search)
        window.location.replace('/login?redirect=' + redirect)
      }
      return Promise.reject(new Error('登录状态已失效，请重新登录'))
    }
    ElMessage({ message: (resp && resp.data && resp.data.msg) || error.message, type: 'error', duration: 5000 })
    return Promise.reject(error)
  }
)

// MyBatis-Plus Page {records,total} -> {list,total}
export function toPageData(res) {
  const page = res.data || {}
  return {
    code: res.code,
    msg: res.msg,
    data: { list: page.records || [], total: page.total || 0 }
  }
}

export default service
