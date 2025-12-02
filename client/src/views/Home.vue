<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <header class="navbar">
      <div class="navbar-brand">
        <h1>智慧物流管理系统</h1>
      </div>
      <div class="navbar-menu">
        <el-menu :default-active="activeIndex" mode="horizontal" @select="handleMenuSelect">
          <el-menu-item index="dashboard">首页</el-menu-item>
          <el-menu-item index="order">订单管理</el-menu-item>
          <el-menu-item index="logistics">物流追踪</el-menu-item>
          <el-menu-item index="warehouse">仓储管理</el-menu-item>
          <el-menu-item index="statistics">数据分析</el-menu-item>
        </el-menu>
      </div>
      <div class="navbar-user">
        <el-dropdown>
          <span class="el-dropdown-link">
            管理员 <i class="el-icon-arrow-down el-icon--right"></i>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item>个人中心</el-dropdown-item>
              <el-dropdown-item>系统设置</el-dropdown-item>
              <el-dropdown-item divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <!-- 主要内容区域 -->
    <main class="main-content">
      <!-- 数据概览卡片 -->
      <div class="dashboard-cards">
        <el-card class="stat-card">
          <div class="stat-card-content">
            <div class="stat-card-title">今日订单</div>
            <div class="stat-card-value">{{ todayOrders }}</div>
            <div class="stat-card-change">
              <span class="increase">+12%</span>
              <span class="compared">较昨日</span>
            </div>
          </div>
          <div class="stat-card-icon">
            <i class="el-icon-s-order"></i>
          </div>
        </el-card>

        <el-card class="stat-card">
          <div class="stat-card-content">
            <div class="stat-card-title">在途货物</div>
            <div class="stat-card-value">{{ inTransit }}</div>
            <div class="stat-card-change">
              <span class="increase">+5%</span>
              <span class="compared">较昨日</span>
            </div>
          </div>
          <div class="stat-card-icon">
            <i class="el-icon-truck"></i>
          </div>
        </el-card>

        <el-card class="stat-card">
          <div class="stat-card-content">
            <div class="stat-card-title">仓库库存</div>
            <div class="stat-card-value">{{ warehouseStock }}</div>
            <div class="stat-card-change">
              <span class="decrease">-3%</span>
              <span class="compared">较昨日</span>
            </div>
          </div>
          <div class="stat-card-icon">
            <i class="el-icon-box"></i>
          </div>
        </el-card>

        <el-card class="stat-card">
          <div class="stat-card-content">
            <div class="stat-card-title">派送完成</div>
            <div class="stat-card-value">{{ completedDeliveries }}</div>
            <div class="stat-card-change">
              <span class="increase">+8%</span>
              <span class="compared">较昨日</span>
            </div>
          </div>
          <div class="stat-card-icon">
            <i class="el-icon-circle-check"></i>
          </div>
        </el-card>
      </div>

      <!-- 图表区域 -->
      <div class="chart-container">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>订单趋势分析</span>
            </div>
          </template>
          <div id="orderTrendChart" class="chart"></div>
        </el-card>

        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>物流状态分布</span>
            </div>
          </template>
          <div id="logisticsStatusChart" class="chart"></div>
        </el-card>
      </div>

      <!-- 最近订单表格 -->
      <div class="recent-orders">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近订单</span>
              <el-button type="text" size="small" class="view-all">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentOrders" style="width: 100%">
            <el-table-column prop="orderId" label="订单编号" width="180"></el-table-column>
            <el-table-column prop="customer" label="客户名称"></el-table-column>
            <el-table-column prop="goods" label="货物名称"></el-table-column>
            <el-table-column prop="status" label="订单状态">
              <template #default="scope">
                <el-tag :type="getStatusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
            <el-table-column prop="action" label="操作" width="100" fixed="right">
              <template #default>
                <el-button type="text" size="small">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>
    </main>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'

export default {
  name: 'Home',
  setup() {
    // 数据状态
    const activeIndex = ref('dashboard')
    const todayOrders = ref(128)
    const inTransit = ref(56)
    const warehouseStock = ref(1254)
    const completedDeliveries = ref(98)
    
    // 最近订单数据
    const recentOrders = ref([
      { orderId: 'OD-20250926-001', customer: '北京科技有限公司', goods: '电子产品', status: '已发货', createTime: '2025-09-26 10:23' },
      { orderId: 'OD-20250926-002', customer: '上海贸易集团', goods: '服装鞋帽', status: '运输中', createTime: '2025-09-26 09:15' },
      { orderId: 'OD-20250926-003', customer: '广州制造企业', goods: '机械设备', status: '已完成', createTime: '2025-09-26 08:40' },
      { orderId: 'OD-20250926-004', customer: '深圳科技公司', goods: '数码产品', status: '待发货', createTime: '2025-09-26 08:15' },
      { orderId: 'OD-20250926-005', customer: '杭州网络公司', goods: '办公设备', status: '运输中', createTime: '2025-09-26 07:50' }
    ])
    
    // 订单趋势图表
    let orderTrendChart = null
    // 物流状态图表
    let logisticsStatusChart = null
    
    // 处理菜单选择
    const handleMenuSelect = (index) => {
      activeIndex.value = index
      // 这里可以添加路由跳转逻辑
    }
    
    // 获取状态标签类型
    const getStatusTagType = (status) => {
      switch (status) {
        case '待发货':
          return 'warning'
        case '已发货':
          return 'primary'
        case '运输中':
          return 'info'
        case '已完成':
          return 'success'
        default:
          return 'default'
      }
    }
    
    // 初始化图表
    const initCharts = () => {
      // 订单趋势图表
      orderTrendChart = echarts.init(document.getElementById('orderTrendChart'))
      const orderTrendOption = {
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['订单数量']
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: ['1月', '2月', '3月', '4月', '5月', '6月']
        },
        yAxis: {
          type: 'value'
        },
        series: [{
          name: '订单数量',
          type: 'line',
          smooth: true,
          data: [120, 132, 101, 134, 90, 230],
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(128, 212, 230, 0.3)' },
              { offset: 1, color: 'rgba(128, 212, 230, 0.1)' }
            ])
          }
        }]
      }
      orderTrendChart.setOption(orderTrendOption)
      
      // 物流状态图表
      logisticsStatusChart = echarts.init(document.getElementById('logisticsStatusChart'))
      const logisticsStatusOption = {
        tooltip: {
          trigger: 'item'
        },
        legend: {
          top: '5%',
          left: 'center'
        },
        series: [{
          name: '物流状态',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: '18',
              fontWeight: 'bold'
            }
          },
          labelLine: {
            show: false
          },
          data: [
            { value: 38, name: '待发货' },
            { value: 45, name: '运输中' },
            { value: 76, name: '已完成' },
            { value: 12, name: '异常订单' }
          ]
        }]
      }
      logisticsStatusChart.setOption(logisticsStatusOption)
      
      // 响应式调整
      window.addEventListener('resize', () => {
        orderTrendChart && orderTrendChart.resize()
        logisticsStatusChart && logisticsStatusChart.resize()
      })
    }
    
    // 组件挂载后初始化图表
    onMounted(() => {
      initCharts()
    })
    
    return {
      activeIndex,
      todayOrders,
      inTransit,
      warehouseStock,
      completedDeliveries,
      recentOrders,
      handleMenuSelect,
      getStatusTagType
    }
  }
}
</script>

<style scoped>
/* 首页容器 */
.home-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

/* 顶部导航栏 */
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  z-index: 1000;
}

.navbar-brand h1 {
  font-size: 20px;
  color: #303133;
  margin: 0;
}

.navbar-menu {
  flex: 1;
  margin: 0 40px;
}

.navbar-user {
  display: flex;
  align-items: center;
}

/* 主要内容区域 */
.main-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

/* 数据概览卡片 */
.dashboard-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  position: relative;
  height: 120px;
  padding: 20px;
}

.stat-card-content {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 100%;
}

.stat-card-title {
  font-size: 14px;
  color: #606266;
}

.stat-card-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-card-change {
  display: flex;
  align-items: center;
  font-size: 12px;
}

.increase {
  color: #67c23a;
  margin-right: 5px;
}

.decrease {
  color: #f56c6c;
  margin-right: 5px;
}

.compared {
  color: #909399;
}

.stat-card-icon {
  position: absolute;
  top: 20px;
  right: 20px;
  font-size: 32px;
  color: rgba(128, 212, 230, 0.3);
}

/* 图表区域 */
.chart-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.chart-card {
  height: 300px;
}

.chart {
  height: calc(100% - 40px);
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 最近订单表格 */
.recent-orders {
  margin-bottom: 20px;
}

.view-all {
  color: #409eff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .dashboard-cards {
    grid-template-columns: 1fr;
  }
  
  .chart-container {
    grid-template-columns: 1fr;
  }
  
  .navbar-menu {
    display: none;
  }
}
</style>