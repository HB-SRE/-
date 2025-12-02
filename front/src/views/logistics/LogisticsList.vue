<template>
  <div class="app-container">
    <div class="search-container">
      <el-card shadow="never">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="物流编号">
            <el-input v-model="searchForm.logisticsNumber" placeholder="请输入物流编号" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
            <el-button type="success" @click="handleAdd">新增物流</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <div class="table-container">
      <el-card shadow="never">
        <el-table 
          :data="tableData" 
          style="width: 100%" 
          v-loading="loading"
          border
          stripe
          highlight-current-row
        >
          <el-table-column prop="logisticsNumber" label="物流单号" width="180" />
          <el-table-column prop="orderNumber" label="订单编号" width="180" />
          <el-table-column prop="vehiclecar" label="配送车辆" width="120">
            <template #default="scope">
              <span>{{ scope.row.vehiclecar || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="employeename" label="配送员" width="120">
            <template #default="scope">
              <span>{{ scope.row.employeename || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="shoujianren" label="收件人" width="120" />
          <el-table-column prop="phone" label="联系电话" width="120" />
          <el-table-column prop="address" label="收件地址" min-width="200" />
          <el-table-column prop="statuslogistics" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.statuslogistics)">
                {{ scope.row.statuslogistics }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="300">
            <template #default="scope">
              <el-button 
                size="small" 
                type="primary" 
                @click="handleAssign(scope.row)"
              >分配</el-button>
              <el-button 
                size="small" 
                type="success" 
                @click="handleViewMap(scope.row)"
              >
                <el-icon><Location /></el-icon>
                地图
              </el-button>
              <el-button 
                size="small" 
                type="warning" 
                @click="handleTrack(scope.row)"
              >跟踪</el-button>
              <el-button 
                size="small" 
                type="danger" 
                @click="handleDelete(scope.row)"
              >删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </div>

    <!-- 物流表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="新增物流"
      width="500px"
    >
      <el-form
        :model="logisticsForm"
        :rules="rules"
        ref="logisticsFormRef"
        label-width="100px"
        class="dialog-form"
      >
        <el-form-item label="订单编号" prop="orderId">
          <el-select 
            v-model="logisticsForm.orderId" 
            placeholder="请选择订单"
            style="width: 100%"
            filterable
          >
            <el-option 
              v-for="order in orderOptions" 
              :key="order.id" 
              :label="order.orderNumber" 
              :value="order.id"
            >
              <div style="display: flex; justify-content: space-between; align-items: center">
                <span>{{ order.orderNumber }}</span>
                <span style="color: #8492a6; font-size: 13px">
                  {{ order.recipientName }} | {{ order.recipientPhone }}
                </span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="配送车辆" prop="vehicleId">
          <el-select 
            v-model="logisticsForm.vehicleId" 
            placeholder="请选择车辆"
            style="width: 100%"
          >
            <el-option 
              v-for="vehicle in vehicleOptions" 
              :key="vehicle.id" 
              :label="vehicle.licensePlate" 
              :value="vehicle.id"
            >
              <span>{{ vehicle.licensePlate }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px">
                {{ vehicle.model }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="配送员" prop="employeeId">
          <el-select 
            v-model="logisticsForm.employeeId" 
            placeholder="请选择配送员"
            style="width: 100%"
            filterable
          >
            <el-option 
              v-for="employee in employeeOptions" 
              :key="employee.id" 
              :label="employee.name" 
              :value="employee.id"
            >
              <span>{{ employee.name }}</span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="物流状态" prop="status">
          <el-select v-model="logisticsForm.status" style="width: 100%">
            <el-option label="待发货" value="待发货" />
            <el-option label="运输中" value="运输中" />
            <el-option label="已送达" value="已送达" />
          </el-select>
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input 
            v-model="logisticsForm.remark" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 分配配送对话框 -->
    <el-dialog
      v-model="assignDialogVisible"
      title="分配配送"
      width="500px"
    >
      <el-form
        :model="assignForm"
        ref="assignFormRef"
        label-width="100px"
      >
        <el-form-item label="订单信息">
          <div style="color: #606266">
            <div>订单号：{{ assignForm.orderNumber }}</div>
            <div>收件人：{{ assignForm.recipient }}</div>
            <div>电话：{{ assignForm.phone }}</div>
          </div>
        </el-form-item>

        <el-form-item label="配送车辆" prop="vehicleId">
          <el-select 
            v-model="assignForm.vehicleId" 
            placeholder="请选择车辆"
            style="width: 100%"
            clearable
          >
            <el-option 
              v-for="vehicle in vehicleOptions" 
              :key="vehicle.id" 
              :label="vehicle.licensePlate" 
              :value="vehicle.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="配送员" prop="employeeId">
          <el-select 
            v-model="assignForm.employeeId" 
            placeholder="请选择配送员"
            style="width: 100%"
            clearable
            filterable
          >
            <el-option 
              v-for="employee in employeeOptions" 
              :key="employee.id" 
              :label="employee.name" 
              :value="employee.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="物流状态" prop="status">
          <el-select 
            v-model="assignForm.status" 
            placeholder="请选择状态"
            style="width: 100%"
          >
            <el-option label="待配送" value="待配送" />
            <el-option label="配送中" value="配送中" />
            <el-option label="已完成" value="已完成" />
            <el-option label="已取消" value="已取消" />
          </el-select>
        </el-form-item>

        <el-form-item label="备注">
          <el-input 
            v-model="assignForm.remark" 
            type="textarea" 
            :rows="3"
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="assignDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleAssignSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 物流跟踪对话框 -->
    <el-dialog
      v-model="trackDialogVisible"
      title="物流跟踪"
      width="600px"
    >
      <el-timeline>
        <el-timeline-item
          v-for="(activity, index) in logisticsTrack"
          :key="index"
          :timestamp="activity.timestamp"
          :type="activity.type"
        >
          {{ activity.content }}
        </el-timeline-item>
      </el-timeline>
      <template #footer>
        <el-button type="primary" @click="handleAddTrack">新增跟踪</el-button>
      </template>
    </el-dialog>

    <!-- 新增跟踪记录对话框 -->
    <el-dialog
      v-model="addTrackDialogVisible"
      title="新增跟踪记录"
      width="500px"
      append-to-body
    >
      <el-form
        :model="trackForm"
        :rules="trackRules"
        ref="trackFormRef"
        label-width="100px"
        class="dialog-form"
      >
        <el-form-item label="跟踪内容" prop="content">
          <el-input 
            v-model="trackForm.content" 
            type="textarea" 
            :rows="3"
            placeholder="请输入跟踪内容"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="trackForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待发货" value="1" />
            <el-option label="运输中" value="2" />
            <el-option label="已送达" value="3" />
            <el-option label="已签收" value="4" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addTrackDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitTrack">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 地图查看对话框 -->
    <el-dialog
      v-model="mapDialogVisible"
      title="物流配送地图 - 路线规划"
      width="900px"
      :close-on-click-modal="false"
      @close="handleMapClose"
    >
      <div class="map-view-container">
        <!-- 物流信息卡片 -->
        <el-card class="logistics-info-card" shadow="never">
          <div class="info-row">
            <div class="info-item">
              <span class="label">物流单号:</span>
              <span class="value">{{ currentLogistics.logisticsNumber }}</span>
            </div>
            <div class="info-item">
              <span class="label">订单编号:</span>
              <span class="value">{{ currentLogistics.orderNumber }}</span>
            </div>
            <div class="info-item">
              <span class="label">状态:</span>
              <el-tag :type="getStatusType(currentLogistics.statuslogistics)" size="small">
                {{ currentLogistics.statuslogistics }}
              </el-tag>
            </div>
          </div>
          <div class="info-row">
            <div class="info-item">
              <span class="label">收件人:</span>
              <span class="value">{{ currentLogistics.shoujianren }}</span>
            </div>
            <div class="info-item">
              <span class="label">联系电话:</span>
              <span class="value">{{ currentLogistics.phone }}</span>
            </div>
          </div>
          <div class="info-row full-width">
            <div class="info-item">
              <span class="label">
                <el-icon color="#f56c6c"><LocationFilled /></el-icon>
                发货地:
              </span>
              <span class="value">{{ warehouseAddress }}</span>
            </div>
          </div>
          <div class="info-row full-width">
            <div class="info-item">
              <span class="label">
                <el-icon color="#67c23a"><LocationFilled /></el-icon>
                收件地址:
              </span>
              <span class="value">{{ currentLogistics.address }}</span>
            </div>
          </div>
        </el-card>

        <!-- 地图容器 -->
        <div id="logistics-map-container" class="logistics-map-container"></div>
        
        <!-- 地图说明 -->
        <div class="map-legend">
          <div class="legend-item">
            <span class="legend-icon red"></span>
            <span>发货地(仓库)</span>
          </div>
          <div class="legend-item">
            <span class="legend-icon blue"></span>
            <span>收件地址</span>
          </div>
          <div class="legend-item">
            <span class="legend-line"></span>
            <span>配送路线</span>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Location, LocationFilled } from '@element-plus/icons-vue'
import axios from 'axios'
import AMapLoader from '@amap/amap-jsapi-loader'

// 搜索表单
const searchForm = reactive({
  logisticsNumber: ''  // 只保留物流编号字段
})

// 表格数据
const tableData = ref([
  {
    logisticsNo: 'WL20240104001',
    orderNo: 'DD20240104001',
    vehicleNo: '京A12345',
    driver: '张三',
    receiverName: '李四',
    receiverPhone: '13900139000',
    receiverAddress: '北京市朝阳区xxx街道xxx号',
    status: '1'
  }
  // 更多模拟数据...
])

// 分页相关
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add')
const logisticsFormRef = ref()
const logisticsForm = reactive({
  orderId: '',       // 订单ID
  vehicleId: '',     // 车辆ID
  employeeId: '',    // 配送员ID
  status: '待发货',
  remark: ''
})

// 分配配送相关
const assignDialogVisible = ref(false)
const assignFormRef = ref()
const assignForm = reactive({
  orderId: null,
  orderNumber: '',
  recipient: '',
  phone: '',
  vehicleId: null,
  employeeId: null,
  status: '待配送',
  remark: ''
})

// 物流跟踪相关
const trackDialogVisible = ref(false)
const addTrackDialogVisible = ref(false)
const trackFormRef = ref()
const trackForm = reactive({
  content: '',
  status: ''
})

// 地图相关
const mapDialogVisible = ref(false)
const logisticsMap = ref(null)
const logisticsMarker = ref(null)
const startMarker = ref(null)
const drivingRoute = ref(null)
const currentLogistics = ref({})

// 仓库位置信息
const warehouseInfo = ref({
  address: '北京市朝阳区建国路93号', // 示例仓库地址
  location: [116.397428, 39.90923] // 示例坐标
})

// 获取默认仓库位置
const fetchDefaultWarehouse = async () => {
  try {
    const response = await axios.get('/api/warehouse/default')
    if (response.data.success && response.data.data) {
      const warehouse = response.data.data
      warehouseInfo.value = {
        address: warehouse.address,
        location: [warehouse.longitude, warehouse.latitude]
      }
    }
  } catch (error) {
    console.error('获取默认仓库失败:', error)
    // 使用默认值
  }
}

const logisticsTrack = ref([
  {
    timestamp: '2024-01-04 10:00:00',
    content: '快件已被揽收',
    type: 'primary'
  },
  {
    timestamp: '2024-01-04 14:00:00',
    content: '快件正在运输中',
    type: 'warning'
  }
])

// 远程搜索相关
const orderLoading = ref(false)
const orderOptions = ref([])
const vehicleOptions = ref([])
const employeeOptions = ref([])

// 车辆和驾驶员列表
const vehicles = ref([
  { id: '1', plateNumber: '京A12345' },
  { id: '2', plateNumber: '京B67890' }
])

const drivers = ref([
  { id: '1', name: '张三' },
  { id: '2', name: '李四' }
])

// 表单验证规则
const rules = {
  orderId: [
    { required: true, message: '请选择订单', trigger: 'change' }
  ],
  vehicleId: [
    { required: true, message: '请选择配送车辆', trigger: 'change' }
  ],
  employeeId: [
    { required: true, message: '请选择配送员', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择物流状态', trigger: 'change' }
  ]
}

const trackRules = {
  content: [
    { required: true, message: '请输入跟踪内容', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 获取状态文本和类型
const getStatusText = (status) => {
  const statusMap = {
    '1': '待发货',
    '2': '运输中',
    '3': '已送达',
    '4': '已签收'
  }
  return statusMap[status] || '未知状态'
}

const getStatusType = (status) => {
  switch (status) {
    case '待发货':
      return 'warning'
    case '运输中':
      return 'primary'
    case '已送达':
      return 'success'
    default:
      return 'info'
  }
}

// 远程搜索订单
const searchOrders = (query) => {
  if (query) {
    orderLoading.value = true
    // TODO: 实现远程搜索逻辑
    setTimeout(() => {
      orderOptions.value = [
        { orderNo: 'DD20240104001' },
        { orderNo: 'DD20240104002' }
      ]
      orderLoading.value = false
    }, 200)
  } else {
    orderOptions.value = []
  }
}

// 前端分页方法
const getPagedData = (data) => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return data.slice(start, end)
}

// 保存完整数据的响应式引用
const fullData = ref([])

// 获取物流列表
const fetchLogisticsList = async () => {
  loading.value = true
  try {
    const response = await axios.get('/api/sugar/logistics/list')
    if (Array.isArray(response.data)) {
      // 保存完整数据到 fullData
      fullData.value = response.data
      total.value = response.data.length
      // 获取当前页数据
      tableData.value = getPagedData(fullData.value)
      console.log('物流列表数据:', response.data)
    } else {
      console.error('接口返回数据格式错误:', response.data)
      ElMessage.error('获取数据失败')
    }
  } catch (error) {
    console.error('获取物流列表失败:', error)
    ElMessage.error('获取物流列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索方法
const handleSearch = async () => {
  currentPage.value = 1
  loading.value = true
  try {
    const response = await axios.get(`/api/sugar/logistics/list/name?name=${searchForm.logisticsNumber}`)
    if (response.data) {
      // 保存查询结果到 fullData
      fullData.value = [response.data]
      total.value = 1
      tableData.value = getPagedData(fullData.value)
      console.log('搜索结果:', response.data)
    } else {
      fullData.value = []
      tableData.value = []
      total.value = 0
      ElMessage.warning('未找到相关物流信息')
    }
  } catch (error) {
    console.error('查询物流失败:', error)
    ElMessage.error('查询失败')
    fullData.value = []
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 重置搜索
const resetSearch = () => {
  searchForm.logisticsNumber = ''
  currentPage.value = 1
  fetchLogisticsList()
}

// 新增物流
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  logisticsForm.orderId = ''
  logisticsForm.vehicleId = ''
  logisticsForm.employeeId = ''
  logisticsForm.status = '待发货'
  logisticsForm.remark = ''
}

// 分配配送
const handleAssign = async (row) => {
  // 从订单号提取orderId
  try {
    const orderResponse = await axios.get(`/api/sugar/orders/list/name?name=${row.orderNumber}`)
    if (orderResponse.data) {
      const order = orderResponse.data
      assignForm.orderId = order.id
      assignForm.orderNumber = row.orderNumber
      assignForm.recipient = row.shoujianren
      assignForm.phone = row.phone
      assignForm.vehicleId = null
      assignForm.employeeId = null
      assignForm.status = row.statuslogistics || '待配送'
      assignForm.remark = ''
      
      assignDialogVisible.value = true
    }
  } catch (error) {
    console.error('获取订单信息失败:', error)
    ElMessage.error('获取订单信息失败')
  }
}

// 提交分配
const handleAssignSubmit = async () => {
  try {
    // 构建物流数据
    const logisticsData = {
      orderId: assignForm.orderId,
      logisticsNumber: `WL${assignForm.orderNumber}`,
      vehicleId: assignForm.vehicleId,
      employeeId: assignForm.employeeId,
      recipient: assignForm.recipient,
      phone: assignForm.phone,
      status: assignForm.status,
      remark: assignForm.remark || '管理员分配'
    }
    
    // 调用API创建或更新物流信息
    await axios.post('/api/sugar/logistics/add', logisticsData)
    
    ElMessage.success('分配成功')
    assignDialogVisible.value = false
    
    // 刷新列表
    fetchLogisticsList()
  } catch (error) {
    console.error('分配失败:', error)
    ElMessage.error('分配失败：' + (error.response?.data?.message || '请稍后重试'))
  }
}

// 查看地图
const handleViewMap = async (row) => {
  currentLogistics.value = row
  console.log('当前物流数据:', row)
  console.log('收件地址坐标:', row.recipientLng, row.recipientLat)
  mapDialogVisible.value = true
  
  // 等待对话框打开后初始化地图
  await nextTick()
  await initLogisticsMap()
}

// 初始化物流地图
const initLogisticsMap = async () => {
  try {
    const AMap = await AMapLoader.load({
      key: '4c86769f978d78182977d850e70cad28',
      version: '2.0',
      plugins: ['AMap.Driving']
    })

    // 创建地图实例
    logisticsMap.value = new AMap.Map('logistics-map-container', {
      zoom: 12,
      center: warehouseLocation,
      viewMode: '2D',
      resizeEnable: true
    })

    // 添加发货地标记(仓库)
    startMarker.value = new AMap.Marker({
      position: warehouseLocation,
      title: '发货地: ' + warehouseAddress,
      icon: '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-red.png',
      label: {
        content: '发货地',
        direction: 'top',
        offset: new AMap.Pixel(0, -5)
      }
    })
    logisticsMap.value.add(startMarker.value)

    // 如果有收件地址和坐标,使用真实坐标
    if (currentLogistics.value.address) {
      // 检查是否有真实坐标
      const hasRealCoords = currentLogistics.value.recipientLng && currentLogistics.value.recipientLat
      console.log('是否有真实坐标:', hasRealCoords)
      console.log('经度:', currentLogistics.value.recipientLng, '纬度:', currentLogistics.value.recipientLat)
      
      // 使用订单中保存的真实坐标
      const destLocation = hasRealCoords
        ? [currentLogistics.value.recipientLng, currentLogistics.value.recipientLat]
        : [
            warehouseLocation[0] + (Math.random() * 0.1 - 0.05), // 如果没有坐标,使用模拟坐标
            warehouseLocation[1] + (Math.random() * 0.1 - 0.05)
          ]
      
      console.log('使用的目的地坐标:', destLocation)
      console.log(hasRealCoords ? '✓ 使用真实坐标' : '✗ 使用模拟坐标')

      // 添加收件地标记
      logisticsMarker.value = new AMap.Marker({
        position: destLocation,
        title: '收件地址: ' + currentLogistics.value.address,
        icon: '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-default.png',
        label: {
          content: currentLogistics.value.shoujianren,
          direction: 'top',
          offset: new AMap.Pixel(0, -5)
        }
      })
      logisticsMap.value.add(logisticsMarker.value)

      // 规划驾车路线
      drivingRoute.value = new AMap.Driving({
        map: logisticsMap.value,
        policy: AMap.DrivingPolicy.LEAST_TIME
      })

      drivingRoute.value.search(
        warehouseLocation,
        destLocation,
        (status, routeResult) => {
          if (status === 'complete') {
            console.log('路线规划成功')
            console.log('距离:', (routeResult.routes[0].distance / 1000).toFixed(2), 'km')
            console.log('预计时间:', Math.round(routeResult.routes[0].time / 60), '分钟')
            
            ElMessage.success(`路线规划成功: ${(routeResult.routes[0].distance / 1000).toFixed(2)}km, 约${Math.round(routeResult.routes[0].time / 60)}分钟`)
            
            // 自动调整视野以显示完整路线
            setTimeout(() => {
              logisticsMap.value.setFitView()
            }, 500)
          } else {
            console.warn('路线规划失败:', status)
            ElMessage.warning('路线规划失败')
          }
        }
      )

      console.log('地图初始化成功,目的地:', destLocation)
    }
  } catch (error) {
    console.error('地图初始化失败:', error)
    ElMessage.error('地图加载失败')
  }
}

// 关闭地图对话框
const handleMapClose = () => {
  if (logisticsMap.value) {
    logisticsMap.value.destroy()
    logisticsMap.value = null
  }
  if (logisticsMarker.value) {
    logisticsMarker.value = null
  }
  if (startMarker.value) {
    startMarker.value = null
  }
  if (drivingRoute.value) {
    drivingRoute.value = null
  }
}

// 查看跟踪
const handleTrack = (row) => {
  trackDialogVisible.value = true
  // TODO: 加载跟踪记录
}

// 新增跟踪
const handleAddTrack = () => {
  addTrackDialogVisible.value = true
  trackForm.content = ''
  trackForm.status = ''
}

// 提交跟踪记录
const submitTrack = async () => {
  if (!trackFormRef.value) return
  await trackFormRef.value.validate((valid) => {
    if (valid) {
      // TODO: 实现提交逻辑
      ElMessage.success('添加跟踪记录成功')
      addTrackDialogVisible.value = false
      // 刷新跟踪记录
    }
  })
}

// 删除物流
const handleDelete = (row) => {
  ElMessageBox.confirm(
    '确认删除该物流记录吗？',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      // 使用物流单号调用删除接口
      await axios.delete(`/api/sugar/logistics/delete/name?name=${row.logisticsNumber}`)
      ElMessage.success('删除成功')
      fetchLogisticsList()
    } catch (error) {
      console.error('删除物流失败:', error)
      ElMessage.error('删除物流失败')
    }
  }).catch(() => {
    // 取消删除操作
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!logisticsFormRef.value) return
  await logisticsFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await axios.post('/api/sugar/logistics/add', logisticsForm)
        ElMessage.success('添加成功')
        dialogVisible.value = false
        // 重新加载列表
        fetchLogisticsList()
      } catch (error) {
        console.error('添加物流失败:', error)
        ElMessage.error('添加物流失败')
      }
    }
  })
}

// 分页方法
const handleSizeChange = (val) => {
  pageSize.value = val
  tableData.value = getPagedData(fullData.value)
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  tableData.value = getPagedData(fullData.value)
}

// 获取订单列表
const fetchOrders = async () => {
  try {
    const response = await axios.get('/api/sugar/orders/list')
    // 只显示待发货的订单
    orderOptions.value = response.data.filter(order => order.status === '待发货')
  } catch (error) {
    console.error('获取订单列表失败:', error)
    ElMessage.error('获取订单列表失败')
  }
}

// 当选择订单时，自动填充收件人信息
const handleOrderChange = (orderId) => {
  const selectedOrder = orderOptions.value.find(order => order.id === orderId)
  if (selectedOrder) {
    // 可以在这里保存订单相关的其他信息，如果后端需要的话
    console.log('选中的订单信息:', selectedOrder)
  }
}

// 获取可用车辆列表
const fetchVehicles = async () => {
  try {
    const response = await axios.get('/api/sugar/vehicle/list')
    vehicleOptions.value = response.data.filter(vehicle => vehicle.status === 'AVAILABLE')
  } catch (error) {
    console.error('获取车辆列表失败:', error)
    ElMessage.error('获取车辆列表失败')
  }
}

// 获取配送员列表
const fetchEmployees = async () => {
  try {
    const response = await axios.get('/api/sugar/employee/list')
    // 只显示职位是配送员的员工
    employeeOptions.value = response.data.filter(employee => employee.position === '配送员')
  } catch (error) {
    console.error('获取配送员列表失败:', error)
    ElMessage.error('获取配送员列表失败')
  }
}

// 组件挂载时加载数据
onMounted(() => {
  fetchLogisticsList()  // 初始化时获取物流列表
  fetchOrders()
  fetchVehicles()
  fetchEmployees()
  fetchDefaultWarehouse()  // 获取默认仓库位置
})

// 组件卸载时清理地图资源
onBeforeUnmount(() => {
  if (logisticsMap.value) {
    logisticsMap.value.destroy()
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/common.scss';

/* 页面特定样式 */
.dialog-footer {
  padding-top: 20px;
  text-align: right;
}

.el-timeline {
  padding: 20px;
}

/* 地图查看样式 */
.map-view-container {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.logistics-info-card {
  margin-bottom: 10px;
}

.info-row {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
}

.info-row.full-width {
  flex-direction: column;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-item .label {
  font-weight: 500;
  color: #606266;
}

.info-item .value {
  color: #303133;
}

.logistics-map-container {
  width: 100%;
  height: 500px;
  border-radius: 4px;
  overflow: hidden;
  border: 1px solid #dcdfe6;
}

.map-legend {
  display: flex;
  gap: 20px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-top: 10px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #606266;
}

.legend-icon {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  display: inline-block;
}

.legend-icon.red {
  background-color: #f56c6c;
}

.legend-icon.blue {
  background-color: #409eff;
}

.legend-line {
  width: 30px;
  height: 3px;
  background-color: #409eff;
  display: inline-block;
}
</style> 