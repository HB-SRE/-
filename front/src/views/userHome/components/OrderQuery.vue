<template>
  <div class="order-query-container">
    <h2 class="page-title">订单查询</h2>
    
    <div class="search-box">
      <el-input
        v-model="orderNo"
        placeholder="请输入订单号"
        clearable
        style="width: 400px; margin-right: 10px;"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="handleSearch" :loading="loading">
        查询
      </el-button>
    </div>
    
    <div v-if="orderInfo" class="order-detail">
      <el-descriptions title="订单信息" :column="2" border>
        <el-descriptions-item label="订单号">
          {{ orderInfo.orderNo }}
        </el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(orderInfo.status)">
            {{ orderInfo.status }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="货物名称">
          {{ orderInfo.goodsName }}
        </el-descriptions-item>
        <el-descriptions-item label="货物重量">
          {{ orderInfo.goodsWeight }} kg
        </el-descriptions-item>
        <el-descriptions-item label="收件人">
          {{ orderInfo.receiverName }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">
          {{ orderInfo.receiverPhone }}
        </el-descriptions-item>
        <el-descriptions-item label="收件地址" :span="2">
          {{ orderInfo.receiverAddress }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ orderInfo.createTime }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ orderInfo.updateTime }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ orderInfo.remark || '无' }}
        </el-descriptions-item>
      </el-descriptions>
    </div>
    
    <el-empty v-else-if="searched && !orderInfo" description="未找到相关订单" />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

const orderNo = ref('')
const loading = ref(false)
const orderInfo = ref(null)
const searched = ref(false)

// 模拟订单数据
const mockOrderData = {
  orderNo: 'ORD20251013001',
  goodsName: '电子产品',
  goodsWeight: 5.5,
  receiverName: '张三',
  receiverPhone: '13800138000',
  receiverAddress: '北京市朝阳区某某街道某某小区1号楼101室',
  status: '运输中',
  createTime: '2025-10-13 10:30:00',
  updateTime: '2025-10-13 14:20:00',
  remark: '请轻拿轻放'
}

const handleSearch = () => {
  if (!orderNo.value.trim()) {
    ElMessage.warning('请输入订单号')
    return
  }
  
  loading.value = true
  searched.value = true
  
  // 模拟API调用
  setTimeout(() => {
    // 这里应该调用实际的API
    if (orderNo.value === 'ORD20251013001') {
      orderInfo.value = mockOrderData
      ElMessage.success('查询成功')
    } else {
      orderInfo.value = null
      ElMessage.warning('未找到该订单')
    }
    loading.value = false
  }, 500)
}

const getStatusType = (status) => {
  const statusMap = {
    '待处理': 'warning',
    '运输中': 'primary',
    '已完成': 'success',
    '已取消': 'info'
  }
  return statusMap[status] || 'info'
}
</script>

<style scoped>
.order-query-container {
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

.search-box {
  margin-bottom: 30px;
  display: flex;
  align-items: center;
}

.order-detail {
  margin-top: 20px;
}
</style>
