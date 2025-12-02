<template>
  <div class="my-logistics-container">
    <h2 class="page-title">我的物流</h2>
    
    <!-- 订单选择 -->
    <el-card class="order-select-card">
      <el-form :inline="true">
        <el-form-item label="选择订单">
          <el-select 
            v-model="selectedOrderId" 
            placeholder="请选择订单" 
            @change="handleOrderChange"
            style="width: 300px"
          >
            <el-option
              v-for="order in myOrders"
              :key="order.id"
              :label="`${order.orderNumber} - ${order.recipientName}`"
              :value="order.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadLogistics" :loading="loading">
            查询物流
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 物流信息展示 -->
    <div v-if="logisticsData" class="logistics-content">
      <!-- 地图容器 -->
      <el-card class="map-card">
        <template #header>
          <div class="card-header">
            <span>实时位置追踪</span>
            <el-tag :type="getStatusType(logisticsData.status)">
              {{ logisticsData.status }}
            </el-tag>
          </div>
        </template>
        <div id="amap-container" class="map-container"></div>
      </el-card>

      <!-- 物流详情 -->
      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="12">
          <el-card class="info-card">
            <template #header>
              <span>物流信息</span>
            </template>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="物流单号">
                {{ logisticsData.logisticsNumber }}
              </el-descriptions-item>
              <el-descriptions-item label="订单号">
                {{ logisticsData.orderNumber }}
              </el-descriptions-item>
              <el-descriptions-item label="配送员">
                {{ logisticsData.employeename || '待分配' }}
              </el-descriptions-item>
              <el-descriptions-item label="车牌号">
                {{ logisticsData.vehiclecar || '待分配' }}
              </el-descriptions-item>
              <el-descriptions-item label="收件人">
                {{ logisticsData.shoujianren }}
              </el-descriptions-item>
              <el-descriptions-item label="联系电话">
                {{ logisticsData.phone }}
              </el-descriptions-item>
              <el-descriptions-item label="收件地址">
                {{ logisticsData.address }}
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>

        <el-col :span="12">
          <el-card class="timeline-card">
            <template #header>
              <span>物流轨迹</span>
            </template>
            <el-timeline>
              <el-timeline-item
                v-for="(item, index) in mockTimeline"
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
        </el-col>
      </el-row>
    </div>

    <el-empty v-else-if="searched && !logisticsData" description="该订单暂无物流信息" />
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import AMapLoader from '@amap/amap-jsapi-loader'

const selectedOrderId = ref(null)
const myOrders = ref([])
const logisticsData = ref(null)
const loading = ref(false)
const searched = ref(false)
const map = ref(null)
const marker = ref(null)

// 模拟物流轨迹数据
const mockTimeline = ref([
  {
    time: '2025-01-13 16:30:00',
    status: '配送中',
    location: '距离目的地约5公里'
  },
  {
    time: '2025-01-13 14:20:00',
    status: '已出库',
    location: '货物已从仓库发出'
  },
  {
    time: '2025-01-13 10:15:00',
    status: '已入库',
    location: '货物已到达本地仓库'
  },
  {
    time: '2025-01-12 18:00:00',
    status: '订单已创建',
    location: '等待配送'
  }
])

// 加载用户订单
onMounted(async () => {
  await loadMyOrders()
})

// 清理地图资源
onBeforeUnmount(() => {
  if (map.value) {
    map.value.destroy()
  }
})

// 加载我的订单列表
const loadMyOrders = async () => {
  try {
    const response = await axios.get('/api/sugar/orders/list')
    if (Array.isArray(response.data)) {
      myOrders.value = response.data
      console.log('加载订单列表:', myOrders.value)
    }
  } catch (error) {
    console.error('加载订单失败:', error)
    ElMessage.error('加载订单列表失败')
  }
}

// 订单选择变化
const handleOrderChange = () => {
  logisticsData.value = null
  searched.value = false
}

// 查询物流信息
const loadLogistics = async () => {
  if (!selectedOrderId.value) {
    ElMessage.warning('请先选择订单')
    return
  }

  loading.value = true
  searched.value = true

  try {
    // 获取订单详情
    const orderResponse = await axios.get(`/api/sugar/orders/${selectedOrderId.value}`)
    const order = orderResponse.data
    
    console.log('订单详情:', order)

    // 根据订单号查询物流信息
    try {
      const logisticsResponse = await axios.get(`/api/sugar/logistics/list/name?name=WL${order.orderNumber}`)
      
      if (logisticsResponse.data) {
        logisticsData.value = logisticsResponse.data
        console.log('物流信息:', logisticsData.value)
        
        // 初始化地图
        await initMap()
        
        ElMessage.success('查询成功')
      } else {
        logisticsData.value = null
        ElMessage.info('该订单暂无物流信息')
      }
    } catch (logisticsError) {
      console.log('物流信息查询失败:', logisticsError)
      logisticsData.value = null
      ElMessage.info('该订单暂无物流信息')
    }
  } catch (error) {
    console.error('查询失败:', error)
    ElMessage.error('查询失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 初始化高德地图
const initMap = async () => {
  try {
    // 使用高德地图 JS API Loader
    const AMap = await AMapLoader.load({
      key: '4c86769f978d78182977d850e70cad28', // 高德地图API Key
      version: '2.0',
      plugins: ['AMap.Marker', 'AMap.Geocoder', 'AMap.Driving']
    })

    // 创建地图实例
    map.value = new AMap.Map('amap-container', {
      zoom: 13,
      center: [116.397428, 39.90923], // 默认中心点（北京）
      viewMode: '3D', // 3D模式
      pitch: 50, // 俯仰角度
      mapStyle: 'amap://styles/normal' // 地图样式
    })

    // 如果有收件地址，进行地理编码
    if (logisticsData.value && logisticsData.value.address) {
      const geocoder = new AMap.Geocoder()
      
      geocoder.getLocation(logisticsData.value.address, (status, result) => {
        if (status === 'complete' && result.geocodes.length) {
          const location = result.geocodes[0].location
          
          // 设置地图中心
          map.value.setCenter([location.lng, location.lat])
          
          // 添加目的地标记
          const destinationMarker = new AMap.Marker({
            position: [location.lng, location.lat],
            title: '目的地',
            icon: '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-red.png',
            offset: new AMap.Pixel(-13, -30)
          })
          
          map.value.add(destinationMarker)
          
          // 添加配送车辆标记（模拟位置）
          const vehiclePosition = [location.lng - 0.01, location.lat + 0.01]
          marker.value = new AMap.Marker({
            position: vehiclePosition,
            title: '配送车辆',
            icon: '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-default.png',
            offset: new AMap.Pixel(-13, -30)
          })
          
          map.value.add(marker.value)
          
          // 绘制路线
          const driving = new AMap.Driving({
            map: map.value,
            panel: null
          })
          
          driving.search(vehiclePosition, [location.lng, location.lat], (status, result) => {
            if (status === 'complete') {
              console.log('路线规划成功')
            }
          })
        } else {
          console.error('地理编码失败:', result)
        }
      })
    }
  } catch (error) {
    console.error('地图初始化失败:', error)
    ElMessage.error('地图加载失败，请检查网络连接')
  }
}

// 获取状态标签类型
const getStatusType = (status) => {
  const statusMap = {
    '待配送': 'warning',
    '配送中': 'primary',
    '已完成': 'success',
    '已取消': 'info'
  }
  return statusMap[status] || 'info'
}
</script>

<style scoped>
.my-logistics-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.order-select-card {
  margin-bottom: 20px;
}

.logistics-content {
  margin-top: 20px;
}

.map-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.map-container {
  width: 100%;
  height: 500px;
  border-radius: 4px;
}

.info-card,
.timeline-card {
  height: 100%;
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
