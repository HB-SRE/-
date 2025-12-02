import './assets/main.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import axios from 'axios'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getUserDataFromStorage, clearUserStorageData } from '@/utils/dataFormat.js'
// import 'echarts/map/js/china'

import App from './App.vue'
import router from './router'

const app = createApp(App)

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(createPinia())
app.use(router)
app.use(ElementPlus, {
  locale: zhCn,
  size: 'default',
  zIndex: 3000
})

// 配置 axios
axios.defaults.baseURL = process.env.NODE_ENV === 'production' ? '' : 'http://localhost:9009'
axios.defaults.timeout = 5000
axios.defaults.headers.post['Content-Type'] = 'application/json'

// 请求拦截器
axios.interceptors.request.use(
  config => {
    // 获取token（优先从localStorage，其次从sessionStorage）
    const token = localStorage.getItem('token') || sessionStorage.getItem('token')
    if (token) {
      config.headers['token'] = token
      console.log('发送请求，携带token:', token.substring(0, 20) + '...')
    } else {
      console.log('发送请求，未携带token')
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response) {
      const { status, data } = error.response
      
      switch (status) {
        case 401:
          // 使用工具函数清除所有本地存储的用户信息
          clearUserStorageData()
          
          // 显示服务器返回的具体错误信息
          const message = data?.msg || '登录状态失效，请重新登录'
          ElMessage.error(message)
          
          // 只有当前不在登录页时才跳转
          if (router.currentRoute.value.path !== '/login') {
            router.push('/login')
          }
          break
          
        case 403:
          const forbiddenMsg = data?.msg || '没有权限进行此操作'
          ElMessage.error(forbiddenMsg)
          break
          
        case 404:
          ElMessage.error('请求的资源不存在')
          break
          
        case 500:
          const serverMsg = data?.msg || '服务器内部错误，请稍后重试'
          ElMessage.error(serverMsg)
          break
          
        default:
          const defaultMsg = data?.msg || '请求失败，请稍后重试'
          ElMessage.error(defaultMsg)
      }
    } else if (error.request) {
      // 请求发送了但没有收到响应
      ElMessage.error('网络连接超时，请检查网络后重试')
    } else {
      // 其他错误
      ElMessage.error('请求配置错误')
    }
    return Promise.reject(error)
  }
)

function loadBMapGLScript(ak) {
  return new Promise((resolve, reject) => {
    if (window.BMapGL) {
      return resolve()
    }

    const script = document.createElement('script')
    script.type = 'text/javascript'
    script.src = `https://api.map.baidu.com/api?v=1.0&type=webgl&ak=${ak}`
    script.onload = resolve
    script.onerror = reject
    document.head.appendChild(script)
  })
}


app.config.globalProperties.$echarts = echarts

app.mount('#app')
