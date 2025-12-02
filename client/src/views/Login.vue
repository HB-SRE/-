<template>
  <div class="login-container">
    <div class="login-form-wrapper">
      <div class="login-title">
        <h2>智慧物流管理系统</h2>
        <p>请输入您的账号信息</p>
      </div>
      
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        label-width="80px"
        class="login-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            prefix-icon="el-icon-user"
          ></el-input>
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="el-icon-lock"
            show-password
          ></el-input>
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            class="login-button"
            @click="handleLogin"
            :loading="loading"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
      
      <div v-if="errorMsg" class="error-message">{{ errorMsg }}</div>
    </div>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { login } from '@/api/auth'
import router from '@/router'

export default {
  name: 'Login',
  setup() {
    const loginFormRef = ref(null)
    const loading = ref(false)
    const errorMsg = ref('')
    
    const loginForm = reactive({
      username: '',
      password: ''
    })
    
    const loginRules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
      ]
    }
    
    const handleLogin = async () => {
      try {
        // 表单验证
        await loginFormRef.value.validate()
        
        // 设置加载状态
        loading.value = true
        errorMsg.value = ''
        
        // 发送登录请求
        const response = await login(loginForm)
        
        if (response && response.success && response.data) {
          // 保存token到localStorage
          if (response.data.token) {
            localStorage.setItem('token', response.data.token)
          }
          
          // 保存用户信息到localStorage
          if (response.data.userInfo) {
            localStorage.setItem('userInfo', JSON.stringify(response.data.userInfo))
          }
          
          // 如果服务器返回了redirectPath，使用它进行跳转
          // 注意：这个跳转也会被request.js中的响应拦截器处理
          if (response.data.redirectPath) {
            router.push(response.data.redirectPath).catch(() => {})
          } else {
            // 否则默认跳转到首页
            router.push('/').catch(() => {})
          }
        } else {
          errorMsg.value = response.message || '登录失败，请重试'
        }
      } catch (error) {
        console.error('登录失败:', error)
        errorMsg.value = '登录失败，请检查网络连接或账号密码是否正确'
      } finally {
        loading.value = false
      }
    }
    
    return {
      loginFormRef,
      loginForm,
      loginRules,
      loading,
      errorMsg,
      handleLogin
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100vh;
  background-color: #f0f2f5;
}

.login-form-wrapper {
  width: 400px;
  padding: 30px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.login-title {
  text-align: center;
  margin-bottom: 30px;
}

.login-title h2 {
  color: #303133;
  margin-bottom: 10px;
}

.login-title p {
  color: #909399;
  font-size: 14px;
}

.login-form {
  width: 100%;
}

.login-button {
  width: 100%;
}

.error-message {
  margin-top: 15px;
  color: #f56c6c;
  font-size: 14px;
  text-align: center;
}
</style>