<template>
  <div class="my-info-container">
    <h2 class="page-title">我的信息</h2>
    
    <el-tabs v-model="activeTab">
      <el-tab-pane label="基本信息" name="basic">
        <el-form :model="userInfo" :rules="rules" ref="userFormRef" label-width="120px">
          <el-form-item label="用户名">
            <el-input v-model="userInfo.username" disabled />
          </el-form-item>
          
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="userInfo.phone" placeholder="请输入手机号" />
          </el-form-item>
          
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="userInfo.email" placeholder="请输入邮箱" />
          </el-form-item>
          
          <el-form-item label="真实姓名">
            <el-input v-model="userInfo.realName" placeholder="请输入真实姓名" />
          </el-form-item>
          
          <el-form-item label="常用地址">
            <el-input 
              v-model="userInfo.address" 
              type="textarea" 
              :rows="3"
              placeholder="请输入常用地址"
            />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleSave">保存修改</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      
      <el-tab-pane label="修改密码" name="password">
        <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="120px">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input 
              v-model="passwordForm.oldPassword" 
              type="password" 
              placeholder="请输入原密码"
              show-password
            />
          </el-form-item>
          
          <el-form-item label="新密码" prop="newPassword">
            <el-input 
              v-model="passwordForm.newPassword" 
              type="password" 
              placeholder="请输入新密码（至少6位）"
              show-password
            />
          </el-form-item>
          
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input 
              v-model="passwordForm.confirmPassword" 
              type="password" 
              placeholder="请再次输入新密码"
              show-password
            />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
            <el-button @click="handleResetPassword">重置</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      
      <el-tab-pane label="账户统计" name="stats">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon" style="background-color: #409eff;">
                  <el-icon :size="30"><Document /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.totalOrders }}</div>
                  <div class="stat-label">总订单数</div>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon" style="background-color: #67c23a;">
                  <el-icon :size="30"><CircleCheck /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.completedOrders }}</div>
                  <div class="stat-label">已完成订单</div>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon" style="background-color: #e6a23c;">
                  <el-icon :size="30"><Clock /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.pendingOrders }}</div>
                  <div class="stat-label">进行中订单</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-card class="account-info-card">
          <template #header>
            <span>账户信息</span>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="注册时间">
              {{ stats.registerTime }}
            </el-descriptions-item>
            <el-descriptions-item label="最后登录">
              {{ stats.lastLoginTime }}
            </el-descriptions-item>
            <el-descriptions-item label="账户状态">
              <el-tag type="success">正常</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="会员等级">
              普通会员
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, CircleCheck, Clock } from '@element-plus/icons-vue'

const activeTab = ref('basic')
const userFormRef = ref()
const passwordFormRef = ref()

const userInfo = reactive({
  username: '',
  phone: '',
  email: '',
  realName: '',
  address: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const stats = reactive({
  totalOrders: 0,
  completedOrders: 0,
  pendingOrders: 0,
  registerTime: '',
  lastLoginTime: ''
})

const rules = {
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

onMounted(() => {
  loadUserInfo()
  loadStats()
})

const loadUserInfo = () => {
  // 从 LocalStorage 获取用户信息
  userInfo.username = localStorage.getItem('username') || '用户'
  // 模拟其他数据
  userInfo.phone = '13800138000'
  userInfo.email = 'user@example.com'
  userInfo.realName = '张三'
  userInfo.address = '北京市朝阳区某某街道'
}

const loadStats = () => {
  // 模拟统计数据
  stats.totalOrders = 15
  stats.completedOrders = 10
  stats.pendingOrders = 5
  stats.registerTime = '2024-01-01 10:00:00'
  stats.lastLoginTime = '2025-10-13 14:30:00'
}

const handleSave = async () => {
  if (!userFormRef.value) return
  
  await userFormRef.value.validate((valid) => {
    if (valid) {
      console.log('保存用户信息:', userInfo)
      ElMessage.success('信息保存成功！')
      // 这里添加保存用户信息的API调用
    }
  })
}

const handleReset = () => {
  loadUserInfo()
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate((valid) => {
    if (valid) {
      console.log('修改密码')
      ElMessage.success('密码修改成功！')
      passwordFormRef.value.resetFields()
      // 这里添加修改密码的API调用
    }
  })
}

const handleResetPassword = () => {
  passwordFormRef.value?.resetFields()
}
</script>

<style scoped>
.my-info-container {
  padding: 20px;
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 15px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.account-info-card {
  margin-top: 20px;
}
</style>
