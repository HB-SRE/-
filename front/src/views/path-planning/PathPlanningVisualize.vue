<template>
  <div class="app-container">
    <div class="visualize-container">
      <el-card shadow="never">
        <div class="visualize-header">
          <h2>路径规划可视化</h2>
          <el-radio-group v-model="algorithmType" @change="handleAlgorithmChange">
              <el-radio-button value="astar">A*算法</el-radio-button>
              <el-radio-button value="genetic">遗传算法</el-radio-button>
            </el-radio-group>
        </div>
        
        <div class="visualize-content">
          <!-- 参数调节面板 -->
          <div class="parameter-panel">
            <el-card shadow="never" title="算法参数">
              <!-- A*算法参数 -->
              <div v-if="algorithmType === 'astar'" class="parameter-section">
                <el-form-item label="启发函数权重">
                  <el-slider 
                    v-model="astarParams.heuristicWeight" 
                    :min="0.1" 
                    :max="5" 
                    :step="0.1" 
                    show-input
                  />
                </el-form-item>
                <el-form-item label="移动成本系数">
                  <el-slider 
                    v-model="astarParams.moveCost" 
                    :min="0.1" 
                    :max="3" 
                    :step="0.1" 
                    show-input
                  />
                </el-form-item>
              </div>
              
              <!-- 遗传算法参数 -->
              <div v-else class="parameter-section">
                <el-form-item label="种群大小">
                  <el-slider 
                    v-model="geneticParams.populationSize" 
                    :min="20" 
                    :max="200" 
                    :step="10" 
                    show-input
                  />
                </el-form-item>
                <el-form-item label="交叉概率">
                  <el-slider 
                    v-model="geneticParams.crossoverRate" 
                    :min="0.1" 
                    :max="1" 
                    :step="0.05" 
                    show-input
                  />
                </el-form-item>
                <el-form-item label="变异概率">
                  <el-slider 
                    v-model="geneticParams.mutationRate" 
                    :min="0.01" 
                    :max="0.3" 
                    :step="0.01" 
                    show-input
                  />
                </el-form-item>
                <el-form-item label="最大迭代次数">
                  <el-slider 
                    v-model="geneticParams.maxGenerations" 
                    :min="50" 
                    :max="500" 
                    :step="50" 
                    show-input
                  />
                </el-form-item>
              </div>
              
              <!-- 执行按钮 -->
              <div class="execute-section">
                <el-button 
                  type="primary" 
                  size="large" 
                  @click="executePathPlanning" 
                  :loading="executing"
                >
                  <el-icon><RefreshRight /></el-icon>
                  执行路径规划
                </el-button>
              </div>
            </el-card>
            
            <!-- 结果统计 -->
            <el-card shadow="never" title="结果统计" v-if="result">
              <div class="result-section">
                <div class="result-item">
                  <span class="label">总距离:</span>
                  <span class="value">{{ formatDistance(result.totalDistance) }}</span>
                </div>
                <div class="result-item">
                  <span class="label">总时间:</span>
                  <span class="value">{{ formatTime(result.totalTime) }}</span>
                </div>
                <div class="result-item">
                  <span class="label">执行时间:</span>
                  <span class="value">{{ result.executionTime }} ms</span>
                </div>
              </div>
            </el-card>
          </div>
          
          <!-- 地图可视化区域 -->
          <div class="map-section">
            <el-card shadow="never" class="map-card">
              <div id="path-planning-map" class="path-planning-map"></div>
              
              <!-- 地图控制 -->
              <div class="map-controls">
                <el-button type="primary" size="small" @click="resetMap">重置地图</el-button>
                <el-button type="success" size="small" @click="fitBounds">适应视野</el-button>
              </div>
            </el-card>
            
            <!-- 路径详情 -->
            <el-card shadow="never" title="路径详情" v-if="result">
              <div class="path-details">
                <el-timeline>
                  <el-timeline-item 
                    v-for="(point, index) in result.path" 
                    :key="index"
                    :timestamp="`点 ${index + 1}`"
                  >
                    <div class="path-point">
                      <span>经度: {{ point.longitude.toFixed(6) }}</span>
                      <span>纬度: {{ point.latitude.toFixed(6) }}</span>
                    </div>
                  </el-timeline-item>
                </el-timeline>
              </div>
            </el-card>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { RefreshRight } from '@element-plus/icons-vue'
import axios from 'axios'
import AMapLoader from '@amap/amap-jsapi-loader'

// 算法类型
const algorithmType = ref('astar')

// 执行状态
const executing = ref(false)

// 地图实例
let pathMap = null
let pathMarkers = []
let pathPolyline = null

// 路径规划结果
const result = ref(null)

// A*算法参数
const astarParams = reactive({
  heuristicWeight: 1.0,
  moveCost: 1.0
})

// 遗传算法参数
const geneticParams = reactive({
  populationSize: 50,
  crossoverRate: 0.8,
  mutationRate: 0.1,
  maxGenerations: 100
})

// 初始化地图
const initPathMap = async () => {
  try {
    const AMap = await AMapLoader.load({
      key: '4c86769f978d78182977d850e70cad28',
      version: '2.0',
      plugins: ['AMap.Driving']
    })

    // 创建地图实例
    pathMap = new AMap.Map('path-planning-map', {
      zoom: 12,
      center: [116.397428, 39.90923],
      viewMode: '2D',
      resizeEnable: true
    })
    
    // 添加点击事件，用于选择起点和终点
    pathMap.on('click', handleMapClick)
    
    console.log('地图初始化成功')
  } catch (error) {
    console.error('地图初始化失败:', error)
    ElMessage.error('地图加载失败')
  }
}

// 地图点击事件处理
const handleMapClick = (e) => {
  // 这里可以添加选择起点和终点的逻辑
  console.log('地图点击位置:', e.lnglat)
}

// 执行路径规划
const executePathPlanning = async () => {
  executing.value = true
  try {
    let response
    
    if (algorithmType === 'astar') {
      // A*算法路径规划
      response = await axios.post('/api/path-planning/astar', {
        startX: 116.480656,
        startY: 39.989679,
        endX: 116.580656,
        endY: 39.999679,
        params: astarParams
      })
    } else {
      // 遗传算法路径规划
      response = await axios.post('/api/path-planning/genetic', {
        warehouseId: 1,
        orders: [
          { orderId: 1, longitude: 116.480656, latitude: 39.989679 },
          { orderId: 2, longitude: 116.500656, latitude: 39.999679 },
          { orderId: 3, longitude: 116.520656, latitude: 40.009679 },
          { orderId: 4, longitude: 116.540656, latitude: 40.019679 },
          { orderId: 5, longitude: 116.560656, latitude: 40.029679 }
        ],
        params: geneticParams
      })
    }
    
    if (response.data.success) {
      result.value = response.data.data
      // 绘制路径
      drawPath(result.value)
      ElMessage.success('路径规划成功')
    } else {
      ElMessage.error('路径规划失败: ' + response.data.message)
    }
  } catch (error) {
    console.error('路径规划失败:', error)
    ElMessage.error('路径规划失败')
  } finally {
    executing.value = false
  }
}

// 绘制路径
const drawPath = (pathResult) => {
  if (!pathMap || !pathResult) return
  
  // 清除之前的标记和路径
  clearPath()
  
  // 获取路径点
  const pathPoints = pathResult.path
  if (!pathPoints || pathPoints.length === 0) return
  
  // 绘制路径
  pathPolyline = new AMap.Polyline({
    path: pathPoints.map(point => [point.longitude, point.latitude]),
    strokeColor: '#36648B',
    strokeWeight: 5,
    strokeOpacity: 0.8,
    map: pathMap
  })
  
  // 添加标记
  pathPoints.forEach((point, index) => {
    const marker = new AMap.Marker({
      position: [point.longitude, point.latitude],
      map: pathMap,
      label: {
        content: index === 0 ? '起点' : index === pathPoints.length - 1 ? '终点' : `点${index + 1}`,
        direction: 'top',
        offset: new AMap.Pixel(0, -20)
      },
      icon: new AMap.Icon({
        size: new AMap.Size(30, 30),
        image: index === 0 ? '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-red.png' : 
               index === pathPoints.length - 1 ? '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-green.png' : 
               '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-blue.png',
        imageSize: new AMap.Size(30, 30)
      })
    })
    pathMarkers.push(marker)
  })
  
  // 调整地图视野
  pathMap.setFitView([pathPolyline, ...pathMarkers])
}

// 清除路径
const clearPath = () => {
  // 清除路径
  if (pathPolyline) {
    pathMap.remove(pathPolyline)
    pathPolyline = null
  }
  
  // 清除标记
  pathMarkers.forEach(marker => {
    pathMap.remove(marker)
  })
  pathMarkers = []
}

// 重置地图
const resetMap = () => {
  clearPath()
  result.value = null
}

// 适应视野
const fitBounds = () => {
  if (pathMap && pathPolyline && pathMarkers.length > 0) {
    pathMap.setFitView([pathPolyline, ...pathMarkers])
  }
}

// 格式化距离
const formatDistance = (distance) => {
  if (distance < 1000) {
    return distance.toFixed(2) + ' 米'
  } else {
    return (distance / 1000).toFixed(2) + ' 公里'
  }
}

// 格式化时间
const formatTime = (time) => {
  return time.toFixed(2) + ' 分钟'
}

// 组件挂载时初始化地图
onMounted(() => {
  nextTick(() => {
    initPathMap()
  })
})
</script>

<style lang="scss" scoped>
@import '@/styles/common.scss';

/* 页面特定样式 */
.visualize-container {
  .visualize-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h2 {
      margin: 0;
      font-size: 24px;
      font-weight: 600;
    }
  }
  
  .visualize-content {
    display: flex;
    gap: 20px;
    
    .parameter-panel {
      width: 350px;
      display: flex;
      flex-direction: column;
      gap: 20px;
      
      .parameter-section {
        display: flex;
        flex-direction: column;
        gap: 15px;
      }
      
      .execute-section {
        margin-top: 20px;
        text-align: center;
      }
      
      .result-section {
        display: flex;
        flex-direction: column;
        gap: 10px;
        
        .result-item {
          display: flex;
          justify-content: space-between;
          
          .label {
            font-weight: 500;
            color: #606266;
          }
          
          .value {
            font-weight: 600;
            color: #303133;
          }
        }
      }
    }
    
    .map-section {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 20px;
      
      .map-card {
        .path-planning-map {
          width: 100%;
          height: 500px;
          border-radius: 4px;
          overflow: hidden;
        }
        
        .map-controls {
          margin-top: 10px;
          display: flex;
          gap: 10px;
          justify-content: center;
        }
      }
      
      .path-details {
        max-height: 300px;
        overflow-y: auto;
        
        .path-point {
          display: flex;
          gap: 20px;
          margin-top: 5px;
          color: #606266;
        }
      }
    }
  }
}
</style>
