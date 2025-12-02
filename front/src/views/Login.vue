<template>
  <VideoBackground :video-src="'/videos/logistics-bg.mp4'" :overlay-opacity="0.4">
    <div class="login-box">
      <h2>物流管理系统</h2>
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef">
        <el-form-item prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入用户名"
            prefix-icon="User"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="loginForm.remember">记住密码</el-checkbox>
          <span>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
            &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</span>
          <el-button type="primary" :loading="loading" @click="register" style="width: 20%">
            注册
          </el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleLogin" style="width: 100%">
            登录系统
          </el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="userLogin" style="width: 100%">
            普通用户登录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </VideoBackground>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import VideoBackground from '@/components/VideoBackground.vue'
import { 
  validateLoginResponse, 
  formatLoginRequest, 
  setUserDataToStorage,
  formatErrorMessage 
} from '@/utils/dataFormat.js'


const router = useRouter()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
  remember: false
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const loginFormRef = ref()

const register = async () => {
  router.push('/register')
}

// 统一的登录处理函数
const performLogin = async (requireAdmin = false) => {
  if (!loginFormRef.value) return

  // 触发表单校验
  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true

    try {
      // 格式化登录请求数据
      const requestData = formatLoginRequest(loginForm)
      
      const res = await axios.post('/api/user/login', requestData)
      const { code, data, msg } = res.data

      if (code === 200) {
        // 验证和格式化响应数据
        const validatedData = validateLoginResponse(data)
        
        // 如果要求管理员权限但用户不是管理员
        if (requireAdmin && validatedData.role !== 'ADMIN') {
          ElMessage.error('无权限访问，仅限管理员')
          return
        }

        // 使用工具函数安全地存储用户信息
        setUserDataToStorage(validatedData)
        
        console.log('登录成功 - 用户角色:', validatedData.role)
        
        // 显示后端返回的成功消息或默认消息
        ElMessage.success(validatedData.message || '登录成功')

        // 使用后端返回的跳转路径，如果没有则使用默认路径
        const redirectPath = validatedData.redirectPath || 
          (validatedData.role === 'ADMIN' ? '/dashboard/index' : '/user/home')
        
        console.log('准备跳转到:', redirectPath)
        
        // 使用 window.location.href 进行页面跳转，避免路由守卫重复重定向
        setTimeout(() => {
          window.location.href = redirectPath
        }, 300)
        
      } else {
        // 显示服务器返回的具体错误信息
        ElMessage.error(msg || '登录失败')
      }
    } catch (err) {
      console.error('登录请求失败:', err)
      
      // 使用工具函数格式化错误消息
      const errorMessage = formatErrorMessage(err)
      ElMessage.error(errorMessage)
    } finally {
      loading.value = false
    }
  })
}

// 普通用户登录
const userLogin = async () => {
  await performLogin(false)
}

// 管理员登录
const handleLogin = async () => {
  await performLogin(true)
}



</script>

<style scoped>
.login-box {
  width: 400px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.login-box h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-weight: 600;
}

.forget-pwd {
  float: right;
  color: #409EFF;
  text-decoration: none;
}

.forget-pwd:hover {
  text-decoration: underline;
}

/* 增强表单样式 */
:deep(.el-input__wrapper) {
  background-color: rgba(255, 255, 255, 0.9);
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

:deep(.el-button--primary:hover) {
  background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
}
</style> 
