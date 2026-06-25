import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  timeout: 30000
})

// 白名单：不需要 token 的接口
const whiteList = ['/auth/login']

request.interceptors.request.use(
  config => {
    // 非白名单接口自动携带 token
    if (!whiteList.some(url => config.url.includes(url))) {
      const token = localStorage.getItem('token')
      if (token) {
        config.headers['Authorization'] = `Bearer ${token}`
      }
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      // 401 未登录或 token 过期，跳回登录页
      if (res.code === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userType')
        localStorage.removeItem('username')
        localStorage.removeItem('nickname')
        window.location.href = '/#/login'
      }
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  error => {
    return Promise.reject(error)
  }
)

export default request
