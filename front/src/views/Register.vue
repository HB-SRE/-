<template>
  <VideoBackground :video-src="'/videos/logistics-bg.mp4'" :overlay-opacity="0.4">
    <el-card class="register-card">
      <template #header>
        <h2>用户注册</h2>
      </template>
      <el-form :model="registerForm" :rules="rules" ref="registerFormRef">
        <el-form-item prop="username">
          <el-input 
            v-model="registerForm.username" 
            placeholder="用户名"
            prefix-icon="User"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input 
            v-model="registerForm.password" 
            type="password" 
            placeholder="密码" 
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input 
            v-model="registerForm.confirmPassword" 
            type="password" 
            placeholder="确认密码" 
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item prop="phone">
          <el-input 
            v-model="registerForm.phone" 
            placeholder="手机号"
            prefix-icon="Phone"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleRegister" style="width: 100%">注册</el-button>
        </el-form-item>
        <el-form-item>
          <el-button @click="$router.push('/login')" style="width: 100%">返回登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </VideoBackground>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import VideoBackground from '@/components/VideoBackground.vue'

const router = useRouter()
const registerFormRef = ref()
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: ''
})

// 密码确认验证器
const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

// 手机号验证器
const validatePhone = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请输入手机号'))
  } else if (!/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ],
  phone: [
    { required: true, validator: validatePhone, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  // 触发表单校验
  await registerFormRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true

    try {
      // 准备发送给后端的数据，不包含confirmPassword字段
      const registerData = {
        username: registerForm.username,
        password: registerForm.password,
        phone: registerForm.phone
      }

      const response = await axios.post('/api/register', registerData)
      const { code, msg } = response.data

      if (code === 200) {
        ElMessage.success('注册成功！即将跳转到登录页面')
        // 延迟跳转，让用户看到成功提示
        setTimeout(() => {
          router.push('/login')
        }, 1500)
      } else {
        ElMessage.error(msg || '注册失败')
      }
    } catch (error) {
      console.error('注册请求失败:', error)
      
      // 处理不同类型的错误
      if (error.response) {
        // 服务器返回了错误响应
        const { code, msg } = error.response.data || {}
        if (code === 400) {
          ElMessage.error(msg || '请求参数错误')
        } else {
          ElMessage.error(msg || '注册失败，请稍后重试')
        }
      } else if (error.request) {
        // 网络请求失败
        ElMessage.error('网络连接失败，请检查网络后重试')
      } else {
        // 其他错误
        ElMessage.error('注册失败，请稍后重试')
      }
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-card {
  width: 400px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

:deep(.el-card__header) {
  background: rgba(255, 255, 255, 0.1);
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
}

:deep(.el-card__header h2) {
  color: #333;
  font-weight: 600;
  margin: 0;
}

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