<template>
  <div class="logistics-status-container">
    <h2 class="page-title">物流状态</h2>
    
    <div class="search-box">
      <el-input
        v-model="trackingNo"
        placeholder="请输入订单号或物流单号"
        clearable
        style="width: 400px; margin-right: 10px;"
      >
        <template #prefix>
          <el-icon><Van /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="handleTrack" :loading="loading">
        查询物流
      </el-button>
    </div>
    
    <div v-if="logisticsInfo" class="logistics-info">
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>物流信息</span>
            <el-tag :type="getStatusType(logisticsInfo.status)">
              {{ logisticsInfo.status }}
            </el-tag>
          </div>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="物流单号">
            {{ logisticsInfo.trackingNo }}
          </el-descriptions-item>
          <el-descriptions-item label="承运公司">
            {{ logisticsInfo.carrier }}
          </el-descriptions-item>
          <el-descriptions-item label="发货地">
            {{ logisticsInfo.origin }}
          </el-descriptions-item>
          <el-descriptions-item label="目的地">
            {{ logisticsInfo.destination }}
          </el-descriptions-item>
          <el-descriptions-item label="预计送达">
            {{ logisticsInfo.estimatedDelivery }}
          </el-descriptions-item>
          <el-descriptions-item label="当前位置">
            {{ logisticsInfo.currentLocation }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>
      
      <el-card class="timeline-card">
        <template #header>
          <span>物流轨迹</span>
        </template>
        <el-timeline>
          <el-timeline-item
            v-for="(item, index) in logisticsInfo.timeline"
            :key="index"
            :timestamp="item.time"
            :type="index === 0 ? 'primary' : 'info'"
            placement="top"
          >
            <div class="timeline-content">
              <div class="timeline-status">{{ item.status }}</div>
              <div class="timeline-location">{{ item.location }}</div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </div>
    
    <el-empty v-else-if="searched && !logisticsInfo" description="未找到物流信息" />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Van } from '@element-plus/icons-vue'

const trackingNo = ref('')
const loading = ref(false)
const logisticsInfo = ref(null)
const searched = ref(false)

// 模拟物流数据
const mockLogisticsData = {
  trackingNo: 'LOG20251013001',
  carrier: '顺丰速运',
  origin: '北京市朝阳区',
  destination: '上海市浦东新区',
  estimatedDelivery: '2025-10-15 18:00',
  currentLocation: '上海市分拨中心',
  status: '运输中',
  timeline: [
    {
      time: '2025-10-13 16:30:00',
      status: '到达上海市分拨中心',
      location: '上海市分拨中心'
    },
    {
      time: '2025-10-13 10:20:00',
      status: '离开天津市转运中心',
      location: '天津市转运中心'
    },
    {
      time: '2025-10-13 06:15:00',
      status: '到达天津市转运中心',
      location: '天津市转运中心'
    },
    {
      time: '2025-10-12 22:30:00',
      status: '离开北京市分拨中心',
      location: '北京市分拨中心'
    },
    {
      time: '2025-10-12 18:00:00',
      status: '快件已揽收',
      location: '北京市朝阳区营业点'
    }
  ]
}

const handleTrack = () => {
  if (!trackingNo.value.trim()) {
    ElMessage.warning('请输入订单号或物流单号')
    return
  }
  
  loading.value = true
  searched.value = true
  
  // 模拟API调用
  setTimeout(() => {
    // 这里应该调用实际的API
    logisticsInfo.value = mockLogisticsData
    ElMessage.success('查询成功')
    loading.value = false
  }, 500)
}

const getStatusType = (status) => {
  const statusMap = {
    '待发货': 'warning',
    '运输中': 'primary',
    '派送中': 'success',
    '已签收': 'success',
    '异常': 'danger'
  }
  return statusMap[status] || 'info'
}
</script>

<style scoped>
.logistics-status-container {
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

.logistics-info {
  margin-top: 20px;
}

.info-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.timeline-card {
  margin-top: 20px;
}

.timeline-content {
  padding: 5px 0;
}

.timeline-status {
  font-weight: 600;
  color: #303133;
  margin-bottom: 5px;
}

.timeline-location {
  color: #909399;
  font-size: 14px;
}
</style>
