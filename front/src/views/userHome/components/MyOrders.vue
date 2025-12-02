<template>
  <div class="my-orders-container">
    <h2 class="page-title">我的订单</h2>
    
    <!-- 订单状态筛选 -->
    <div class="filter-container">
      <el-radio-group v-model="activeName" @change="handleChange">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="待支付">待支付</el-radio-button>
          <el-radio-button value="待发货">待发货</el-radio-button>
          <el-radio-button value="已发货">已发货</el-radio-button>
          <el-radio-button value="已完成">已完成</el-radio-button>
        </el-radio-group>
      <el-button type="primary" :icon="Refresh" @click="fetchOrders" style="margin-left: 10px">刷新</el-button>
    </div>
    
    <el-table :data="orderList" style="width: 100%" v-loading="loading" border stripe>
      <el-table-column prop="orderNumber" label="订单号" width="180" />
      <el-table-column prop="recipientName" label="收件人" width="120" />
      <el-table-column prop="recipientPhone" label="联系电话" width="130" />
      <el-table-column prop="address" label="收件地址" min-width="200" show-overflow-tooltip />
      <el-table-column prop="status" label="订单状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="paymentStatus" label="支付状态" width="100">
        <template #default="scope">
          <el-tag :type="getPaymentStatusType(scope.row.paymentStatus)">
            {{ getPaymentStatusText(scope.row.paymentStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="200">
        <template #default="scope">
          <el-button size="small" @click="handleView(scope.row)">查看详情</el-button>
          <el-button 
            size="small" 
            type="primary"
            @click="handlePay(scope.row)"
            v-if="scope.row.paymentStatus === 'UNPAID'"
          >
            去支付
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import axios from 'axios'

const loading = ref(false)
const orderList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const statusFilter = ref('')
const detailVisible = ref(false)
const detailData = ref({})

onMounted(() => {
  fetchOrders()
})

// 获取我的订单列表
const fetchOrders = async () => {
  loading.value = true
  try {
    const response = await axios.get('/api/sugar/orders/list')
    
    if (Array.isArray(response.data)) {
      // 后端已经根据用户角色过滤了订单，这里只需要处理状态筛选
      let orders = response.data
      
      // 按状态筛选
      if (statusFilter.value) {
        orders = orders.filter(order => order.status === statusFilter.value)
      }
      
      // 按创建时间倒序排序
      orders.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
      
      orderList.value = orders
      total.value = orders.length
      
      console.log('我的订单列表:', orders)
    } else {
      ElMessage.error('获取订单列表失败')
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
    ElMessage.error('获取订单列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 状态筛选变化
const handleFilterChange = () => {
  fetchOrders()
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取订单状态标签类型
const getStatusType = (status) => {
  const statusMap = {
    '待支付': 'danger',
    '待发货': 'warning',
    '已发货': 'primary',
    '已完成': 'success',
    '已取消': 'info'
  }
  return statusMap[status] || 'info'
}

// 获取支付状态标签类型
const getPaymentStatusType = (paymentStatus) => {
  switch (paymentStatus) {
    case 'UNPAID':
      return 'danger'
    case 'PAID':
      return 'success'
    case 'REFUNDED':
      return 'warning'
    default:
      return 'info'
  }
}

// 获取支付状态文本
const getPaymentStatusText = (paymentStatus) => {
  switch (paymentStatus) {
    case 'UNPAID':
      return '未支付'
    case 'PAID':
      return '已支付'
    case 'REFUNDED':
      return '已退款'
    default:
      return '未知'
  }
}

// 查看订单详情
const handleView = async (row) => {
  try {
    const response = await axios.get(`/api/sugar/orders/${row.id}`)
    detailData.value = response.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('获取订单详情失败')
  }
}

// 去支付
const handlePay = async (row) => {
  try {
    // 检查支付记录是否存在
    const paymentResponse = await axios.get(`/api/payment/order/${row.orderNumber}`)
    
    if (paymentResponse.data.code === 200 && paymentResponse.data.data) {
      // 支付记录存在，直接发起支付
      const payment = paymentResponse.data.data
      
      const paymentData = {
        orderNo: row.orderNumber,
        totalAmount: payment.amount.toFixed(2),
        subject: `物流订单-${row.orderNumber}`
      }
      
      const payResponse = await axios.post('/api/alipay/pay', null, {
        params: paymentData
      })
      
      if (payResponse.data.code === 200) {
        const payForm = payResponse.data.form
        const div = document.createElement('div')
        div.innerHTML = payForm
        document.body.appendChild(div)
        
        const alipayForm = div.querySelector('form')
        if (alipayForm) {
          alipayForm.submit()
          ElMessage.success('正在跳转到支付页面...')
          setTimeout(() => document.body.removeChild(div), 1000)
        }
      } else {
        ElMessage.error('支付页面生成失败')
      }
    } else {
      ElMessage.error('支付记录不存在，请重新创建订单')
    }
  } catch (error) {
    console.error('发起支付失败:', error)
    ElMessage.error('发起支付失败，请稍后重试')
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchOrders()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchOrders()
}
</script>

<style scoped>
.my-orders-container {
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

.filter-container {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
