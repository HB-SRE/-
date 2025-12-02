<template>
  <div class="user-home-wrapper">
    <!-- 顶部栏 -->
    <div class="top-bar">
      <div class="left-area">
        <span class="system-title">物流管理系统</span>
      </div>
      <div class="right-area">
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="32" :icon="UserFilled" />
            <span class="username">{{ username }}</span>
            <el-icon class="el-icon--right">
              <arrow-down />
            </el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 导航栏 -->
    <div class="nav-bar">
      <div class="nav-buttons">
        <el-button 
          :type="currentPage === 'createOrder' ? 'primary' : ''" 
          @click="handleCreateOrder" 
          :icon="Plus"
        >
          下单
        </el-button>
        <el-button 
          :type="currentPage === 'myOrders' ? 'primary' : ''" 
          @click="handleMyOrders" 
          :icon="List"
        >
          我的订单
        </el-button>
        <el-button 
          :type="currentPage === 'myLogistics' ? 'primary' : ''" 
          @click="handleMyLogistics" 
          :icon="Van"
        >
          我的物流
        </el-button>
        <el-button 
          :type="currentPage === 'myInfo' ? 'primary' : ''" 
          @click="handleMyInfo" 
          :icon="User"
        >
          我的信息
        </el-button>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="user-home-container">
      <!-- 欢迎页面 -->
      <div v-if="currentPage === 'welcome'" class="welcome-content">
        <h1 class="welcome-title">欢迎来到物流管理系统</h1>
        <p class="welcome-message">您好，{{ username }}！</p>
        <p class="welcome-hint">请点击上方导航栏选择功能</p>
      </div>
      
      <!-- 动态组件 -->
      <div v-else class="page-content">
        <component :is="currentComponent" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, shallowRef } from 'vue'
import { useRouter } from 'vue-router'
import { UserFilled, ArrowDown, Plus, List, Search, Van, User } from '@element-plus/icons-vue'

// 导入子组件
import CreateOrder from './components/CreateOrder.vue'
import MyOrders from './components/MyOrders.vue'
import MyLogistics from './components/MyLogistics.vue'
import MyInfo from './components/MyInfo.vue'

const router = useRouter()
const username = ref('用户')
const currentPage = ref('welcome') // 当前页面：welcome, createOrder, myOrders, orderQuery, logisticsStatus, myInfo
const currentComponent = shallowRef(null) // 当前显示的组件

onMounted(() => {
  // 从 LocalStorage 获取用户名
  const storedUsername = localStorage.getItem('username')
  if (storedUsername) {
    username.value = storedUsername
  }
})

const handleCommand = (command) => {
  if (command === 'logout') {
    // 清除本地存储
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
    localStorage.removeItem('userId')
    localStorage.removeItem('loginTimestamp')
    // 跳转到登录页
    router.push('/login')
  }
}

// 处理下单按钮点击
const handleCreateOrder = () => {
  currentPage.value = 'createOrder'
  currentComponent.value = CreateOrder
}

// 处理我的订单按钮点击
const handleMyOrders = () => {
  currentPage.value = 'myOrders'
  currentComponent.value = MyOrders
}

// 处理我的物流按钮点击
const handleMyLogistics = () => {
  currentPage.value = 'myLogistics'
  currentComponent.value = MyLogistics
}

// 处理我的信息按钮点击
const handleMyInfo = () => {
  currentPage.value = 'myInfo'
  currentComponent.value = MyInfo
}
</script>

<style scoped>
.user-home-wrapper {
  position: relative;
  height: 100vh;
  width: 100%;
}

/* 顶部栏样式 */
.top-bar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 60px;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  z-index: 1000;
}

.left-area {
  display: flex;
  align-items: center;
}

.system-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.right-area {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 0 8px;
}

.username {
  margin: 0 8px;
  color: #606266;
  font-size: 14px;
}

/* 导航栏样式 */
.nav-bar {
  position: fixed;
  top: 60px;
  left: 0;
  right: 0;
  height: 50px;
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  padding: 0 20px;
  z-index: 999;
}

.nav-buttons {
  display: flex;
  gap: 12px;
  align-items: center;
}

/* 主内容区样式 */
.user-home-container {
  min-height: 100vh;
  background-color: #f0f2f5;
  padding: 130px 20px 20px;
}

.welcome-content {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 150px);
  text-align: center;
}

.welcome-title {
  font-size: 32px;
  color: #303133;
  margin-bottom: 20px;
  font-weight: 600;
}

.welcome-message {
  font-size: 20px;
  color: #606266;
  margin: 0 0 10px 0;
}

.welcome-hint {
  font-size: 14px;
  color: #909399;
  margin-top: 10px;
}

.page-content {
  max-width: 1200px;
  margin: 0 auto;
}

/* 响应式设计 */
@media screen and (max-width: 1023px) {
  .welcome-title {
    font-size: 28px;
  }
  
  .welcome-message {
    font-size: 18px;
  }
}

@media screen and (max-width: 767px) {
  .user-home-container {
    padding: 120px 10px 10px;
  }
  
  .welcome-title {
    font-size: 24px;
  }
  
  .welcome-message {
    font-size: 16px;
  }
  
  .welcome-hint {
    font-size: 12px;
  }
  
  .system-title {
    font-size: 16px;
  }
  
  .nav-bar {
    padding: 0 10px;
    overflow-x: auto;
  }
  
  .nav-buttons {
    gap: 8px;
  }
  
  .nav-buttons .el-button {
    font-size: 13px;
    padding: 8px 12px;
  }
  
  .page-content {
    padding: 0;
  }
}
</style>
