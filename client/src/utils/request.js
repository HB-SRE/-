import axios from 'axios'
import router from '@/router'

// 创建axios实例
const request = axios.create({
  baseURL: process.env.VUE_APP_BASE_API || '', // API基础URL
  timeout: 5000 // 请求超时时间
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 在发送请求之前做些什么
    // 例如：添加token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    // 对请求错误做些什么
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    
    // 检查是否包含登录信息和跳转路径
    if (res && res.success && res.data && res.data.redirectPath) {
      // 如果存在跳转路径，执行路由跳转
      router.push(res.data.redirectPath).catch(() => {})
    }
    
    return res
  },
  error => {
    // 处理响应错误
    console.error('响应错误:', error)
    
    // 处理未授权错误
    if (error.response && error.response.status === 401) {
      // 清除token和用户信息
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      // 跳转到登录页（如果存在的话）
      // router.push('/login').catch(() => {})
    }
    
    return Promise.reject(error)
  }
)

export default request