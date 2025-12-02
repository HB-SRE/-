<template>
  <div class="payment-status-checker">
    <el-dialog 
      v-model="dialogVisible" 
      title="支付状态检查" 
      width="500px"
      :close-on-click-modal="false"
    >
      <div class="status-content">
        <div class="order-info">
          <h4>订单信息</h4>
          <p><strong>订单号：</strong>{{ orderNumber }}</p>
          <p><strong>支付金额：</strong>¥{{ amount }}</p>
        </div>
        
        <div class="payment-status">
          <h4>支付状态</h4>
          <div class="status-display">
            <el-tag 
              :type="getStatusType(paymentStatus)" 
              size="large"
              class="status-tag"
            >
              {{ getStatusText(paymentStatus) }}
            </el-tag>
            
            <div v-if="paymentStatus === 'PENDING'" class="checking-animation">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>正在检查支付状态...</span>
            </div>
          </div>
          
          <div v-if="paymentInfo" class="payment-details">
            <p><strong>支付方式：</strong>{{ getPaymentMethodText(paymentInfo.paymentMethod) }}</p>
            <p><strong>创建时间：</strong>{{ formatTime(paymentInfo.createdAt) }}</p>
            <p v-if="paymentInfo.paidAt"><strong>支付时间：</strong>{{ formatTime(paymentInfo.paidAt) }}</p>
            <p v-if="paymentInfo.thirdPartyTransactionId"><strong>交易号：</strong>{{ paymentInfo.thirdPartyTransactionId }}</p>
            <p v-if="paymentInfo.failureReason"><strong>失败原因：</strong>{{ paymentInfo.failureReason }}</p>
          </div>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
          <el-button 
            type="primary" 
            @click="checkPaymentStatus"
            :loading="checking"
          >
            刷新状态
          </el-button>
          <el-button 
            v-if="paymentStatus === 'PENDING'" 
            type="warning" 
            @click="cancelPayment"
          >
            取消支付
          </el-button>
          <el-button 
            v-if="paymentStatus === 'PENDING' || paymentStatus === 'PROCESSING'" 
            type="success" 
            @click="simulatePaymentSuccess"
          >
            测试支付成功
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import axios from 'axios'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  orderNumber: {
    type: String,
    required: true
  },
  amount: {
    type: [String, Number],
    default: '0.00'
  }
})

const emit = defineEmits(['update:visible', 'payment-success', 'payment-failed', 'payment-cancelled'])

const dialogVisible = ref(false)
const paymentStatus = ref('PENDING')
const paymentInfo = ref(null)
const checking = ref(false)
let checkInterval = null

// 监听visible属性变化
watch(() => props.visible, (newVal) => {
  dialogVisible.value = newVal
  if (newVal) {
    startChecking()
  } else {
    stopChecking()
  }
})

// 监听对话框关闭
watch(dialogVisible, (newVal) => {
  emit('update:visible', newVal)
  if (!newVal) {
    stopChecking()
  }
})

// 开始检查支付状态
const startChecking = () => {
  checkPaymentStatus()
  // 每5秒检查一次支付状态
  checkInterval = setInterval(() => {
    if (paymentStatus.value === 'PENDING' || paymentStatus.value === 'PROCESSING') {
      checkPaymentStatus()
    } else {
      stopChecking()
    }
  }, 5000)
}

// 停止检查
const stopChecking = () => {
  if (checkInterval) {
    clearInterval(checkInterval)
    checkInterval = null
  }
}

// 检查支付状态
const checkPaymentStatus = async () => {
  if (!props.orderNumber) return
  
  checking.value = true
  
  try {
    const response = await axios.get(`/api/payment/check/${props.orderNumber}`)
    
    if (response.data.code === 200) {
      const data = response.data.data
      paymentStatus.value = data.paymentStatus || 'UNKNOWN'
      paymentInfo.value = data.paymentInfo
      
      console.log('支付状态检查结果:', data)
      
      // 根据状态触发相应事件
      if (paymentStatus.value === 'SUCCESS') {
        ElMessage.success('支付成功！')
        emit('payment-success', data)
        stopChecking()
      } else if (paymentStatus.value === 'FAILED') {
        ElMessage.error('支付失败')
        emit('payment-failed', data)
        stopChecking()
      } else if (paymentStatus.value === 'CANCELLED') {
        ElMessage.warning('支付已取消')
        emit('payment-cancelled', data)
        stopChecking()
      }
    } else {
      ElMessage.error('检查支付状态失败：' + response.data.message)
    }
  } catch (error) {
    console.error('检查支付状态失败:', error)
    ElMessage.error('检查支付状态失败，请稍后重试')
  } finally {
    checking.value = false
  }
}

// 取消支付
const cancelPayment = async () => {
  try {
    const response = await axios.post(`/api/payment/cancel/${props.orderNumber}`)
    
    if (response.data.code === 200) {
      ElMessage.success('支付已取消')
      paymentStatus.value = 'CANCELLED'
      emit('payment-cancelled', { orderNumber: props.orderNumber })
      stopChecking()
    } else {
      ElMessage.error('取消支付失败：' + response.data.message)
    }
  } catch (error) {
    console.error('取消支付失败:', error)
    ElMessage.error('取消支付失败，请稍后重试')
  }
}

// 获取状态类型（用于el-tag的type属性）
const getStatusType = (status) => {
  const statusMap = {
    'PENDING': 'warning',
    'PROCESSING': 'primary',
    'SUCCESS': 'success',
    'FAILED': 'danger',
    'CANCELLED': 'info',
    'REFUNDED': 'warning'
  }
  return statusMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    'PENDING': '待支付',
    'PROCESSING': '支付中',
    'SUCCESS': '支付成功',
    'FAILED': '支付失败',
    'CANCELLED': '已取消',
    'REFUNDED': '已退款',
    'UNKNOWN': '未知状态'
  }
  return statusMap[status] || '未知状态'
}

// 获取支付方式文本
const getPaymentMethodText = (method) => {
  const methodMap = {
    'ALIPAY': '支付宝',
    'WECHAT': '微信支付',
    'BANK': '银行卡',
    'CASH': '现金'
  }
  return methodMap[method] || method
}

// 格式化时间
const formatTime = (timestamp) => {
  if (!timestamp) return '-'
  return new Date(timestamp).toLocaleString('zh-CN')
}

// 模拟支付成功（测试用）
const simulatePaymentSuccess = async () => {
  try {
    const response = await axios.post(`/api/payment/simulate-success/${props.orderNumber}`)
    
    if (response.data.code === 200) {
      ElMessage.success('模拟支付成功！')
      // 立即检查支付状态
      setTimeout(() => {
        checkPaymentStatus()
      }, 500)
    } else {
      ElMessage.error('模拟支付失败：' + response.data.message)
    }
  } catch (error) {
    console.error('模拟支付失败:', error)
    ElMessage.error('模拟支付失败，请稍后重试')
  }
}

// 暴露方法给父组件
defineExpose({
  checkPaymentStatus,
  startChecking,
  stopChecking,
  simulatePaymentSuccess
})
</script>

<style scoped>
.payment-status-checker {
  .status-content {
    .order-info, .payment-status {
      margin-bottom: 20px;
      
      h4 {
        margin: 0 0 10px 0;
        color: #303133;
        font-size: 16px;
      }
      
      p {
        margin: 5px 0;
        color: #606266;
      }
    }
    
    .status-display {
      display: flex;
      align-items: center;
      gap: 15px;
      margin-bottom: 15px;
      
      .status-tag {
        font-size: 14px;
        padding: 8px 16px;
      }
      
      .checking-animation {
        display: flex;
        align-items: center;
        gap: 8px;
        color: #409eff;
        
        .el-icon {
          font-size: 16px;
        }
      }
    }
    
    .payment-details {
      background: #f5f7fa;
      padding: 15px;
      border-radius: 4px;
      border-left: 4px solid #409eff;
      
      p {
        margin: 8px 0;
        font-size: 14px;
      }
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>