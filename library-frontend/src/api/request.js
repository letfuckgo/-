import axios from 'axios'
import { getBasicAuthHeader, removeUser } from '../utils/auth'
import router from '../router'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器：自动添加 Basic Auth 头
request.interceptors.request.use(config => {
  const authHeader = getBasicAuthHeader()
  if (authHeader) {
    config.headers.Authorization = authHeader
  }
  return config
}, error => Promise.reject(error))

// 响应拦截器：统一处理
request.interceptors.response.use(
  response => {
    const res = response.data
    // 如果响应数据为 null 或 undefined，直接返回空对象，避免后续报错
    if (res === null || res === undefined) {
      return { code: 200, message: 'success' } // 或根据实际情况
    }
    // 若后端返回的是字符串（如 "已删除"），包装成统一结构
    if (typeof res === 'string') {
      return { code: 200, message: res, data: null }
    }
    // 处理 401 未认证
    if (res.code === 401) {
      removeUser()
      router.push('/login')
      return Promise.reject(new Error('未认证'))
    }
    // 处理 403 无权限
    if (res.code === 403) {
      ElMessage.error('无权限操作')
      router.push('/profile')
      return Promise.reject(new Error('无权限'))
    }
    return res
  },
  error => {
    if (error.response?.status === 401) {
      removeUser()
      router.push('/login')
    } else if (error.response?.status === 403) {
      ElMessage.error('无权限访问')
      router.push('/profile')
    } else {
      ElMessage.error(error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)

export default request