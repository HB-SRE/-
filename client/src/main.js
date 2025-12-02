import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
// 导入axios请求配置
import request from './utils/request'

// 将axios实例挂载到全局
global.request = request

// 创建Vue应用实例
const app = createApp(App)

// 使用Pinia状态管理
const pinia = createPinia()
app.use(pinia)

// 使用Vue Router路由管理
app.use(router)

// 使用Element Plus UI组件库
app.use(ElementPlus)

// 挂载应用
app.mount('#app')

// 应用初始化时检查登录状态
const checkLoginStatus = async () => {
  try {
    // 检查localStorage中是否存在token
    const token = localStorage.getItem('token')
    if (token) {
      // 如果存在token，尝试获取用户信息
      const response = await request({
        url: '/user/info',
        method: 'get'
      })
      
      if (response && response.success) {
        // 保存用户信息到localStorage
        localStorage.setItem('userInfo', JSON.stringify(response.data))
        
        // 检查是否需要重定向
        const currentPath = router.currentRoute.value.path
        // 如果当前不在首页，则跳转到首页
        if (currentPath !== '/') {
          router.push('/').catch(() => {})
        }
      }
    }
  } catch (error) {
    console.error('检查登录状态失败:', error)
    // 如果获取用户信息失败，清除token
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
}

// 执行登录状态检查
checkLoginStatus()