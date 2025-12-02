<template>
  <div class="app-container">
    <div class="search-container">
      <el-card shadow="never">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="仓库名称">
            <el-input v-model="searchForm.name" placeholder="请输入仓库名称" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
            <el-button type="success" @click="handleAdd">新增仓库</el-button>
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
          <el-table-column prop="id" label="仓库ID" width="80" />
          <el-table-column prop="name" label="仓库名称" width="150" />
          <el-table-column prop="address" label="仓库地址" min-width="200" />
          <el-table-column prop="longitude" label="经度" width="120" />
          <el-table-column prop="latitude" label="纬度" width="120" />
          <el-table-column prop="isDefault" label="是否默认" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.isDefault" type="success">是</el-tag>
              <el-tag v-else type="info">否</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
                {{ scope.row.status === 'ACTIVE' ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" fixed="right" width="250">
            <template #default="scope">
              <el-button 
                size="small" 
                type="primary" 
                @click="handleEdit(scope.row)"
              >编辑</el-button>
              <el-button 
                size="small" 
                type="warning" 
                @click="handleSetDefault(scope.row)"
                :disabled="scope.row.isDefault"
              >设为默认</el-button>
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

    <!-- 仓库表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增仓库' : '编辑仓库'"
      width="600px"
    >
      <el-form
        :model="warehouseForm"
        :rules="rules"
        ref="warehouseFormRef"
        label-width="100px"
        class="dialog-form"
      >
        <el-form-item label="仓库名称" prop="name">
          <el-input v-model="warehouseForm.name" placeholder="请输入仓库名称" />
        </el-form-item>
        
        <el-form-item label="仓库地址" prop="address">
          <el-input v-model="warehouseForm.address" type="textarea" :rows="2" placeholder="请输入仓库地址" />
        </el-form-item>
        
        <el-form-item label="经度" prop="longitude">
          <el-input v-model="warehouseForm.longitude" type="number" placeholder="请输入经度" />
        </el-form-item>
        
        <el-form-item label="纬度" prop="latitude">
          <el-input v-model="warehouseForm.latitude" type="number" placeholder="请输入纬度" />
        </el-form-item>
        
        <el-form-item label="地图选择位置">
          <div class="map-container">
            <div id="warehouse-map" class="warehouse-map"></div>
            <el-button type="primary" size="small" @click="handleLocate">获取当前位置</el-button>
          </div>
        </el-form-item>
        
        <el-form-item label="是否默认">
          <el-switch v-model="warehouseForm.isDefault" />
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="warehouseForm.status" style="width: 100%">
            <el-option label="启用" value="ACTIVE" />
            <el-option label="禁用" value="INACTIVE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import AMapLoader from '@amap/amap-jsapi-loader'

// 搜索表单
const searchForm = reactive({
  name: ''
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add')
const warehouseFormRef = ref()
const warehouseForm = reactive({
  id: null,
  name: '',
  address: '',
  longitude: null,
  latitude: null,
  isDefault: false,
  status: 'ACTIVE'
})

// 地图相关
let warehouseMap = null
let warehouseMarker = null

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入仓库名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入仓库地址', trigger: 'blur' },
    { min: 5, max: 200, message: '长度在 5 到 200 个字符', trigger: 'blur' }
  ],
  longitude: [
    { required: true, message: '请输入经度', trigger: 'blur' },
    { type: 'number', message: '请输入有效的经度', trigger: 'blur' }
  ],
  latitude: [
    { required: true, message: '请输入纬度', trigger: 'blur' },
    { type: 'number', message: '请输入有效的纬度', trigger: 'blur' }
  ]
}

// 获取仓库列表
const fetchWarehouseList = async () => {
  loading.value = true
  try {
    const response = await axios.get('/api/warehouse/list')
    if (Array.isArray(response.data.data)) {
      tableData.value = response.data.data
      total.value = response.data.data.length
    } else {
      console.error('接口返回数据格式错误:', response.data)
      ElMessage.error('获取数据失败')
    }
  } catch (error) {
    console.error('获取仓库列表失败:', error)
    ElMessage.error('获取仓库列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索方法
const handleSearch = () => {
  // 这里可以添加搜索逻辑
  fetchWarehouseList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.name = ''
  fetchWarehouseList()
}

// 新增仓库
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  // 重置表单
  warehouseForm.id = null
  warehouseForm.name = ''
  warehouseForm.address = ''
  warehouseForm.longitude = null
  warehouseForm.latitude = null
  warehouseForm.isDefault = false
  warehouseForm.status = 'ACTIVE'
  
  // 等待对话框打开后初始化地图
  nextTick(() => {
    initWarehouseMap()
  })
}

// 编辑仓库
const handleEdit = (row) => {
  dialogType.value = 'edit'
  dialogVisible.value = true
  // 填充表单数据
  warehouseForm.id = row.id
  warehouseForm.name = row.name
  warehouseForm.address = row.address
  warehouseForm.longitude = row.longitude
  warehouseForm.latitude = row.latitude
  warehouseForm.isDefault = row.isDefault
  warehouseForm.status = row.status
  
  // 等待对话框打开后初始化地图
  nextTick(() => {
    initWarehouseMap()
    // 设置地图中心点和标记
    if (warehouseMap && row.longitude && row.latitude) {
      warehouseMap.setCenter([row.longitude, row.latitude])
      if (warehouseMarker) {
        warehouseMarker.setPosition([row.longitude, row.latitude])
      } else {
        warehouseMarker = new AMap.Marker({
          position: [row.longitude, row.latitude],
          map: warehouseMap
        })
      }
    }
  })
}

// 设为默认仓库
const handleSetDefault = async (row) => {
  try {
    await axios.put(`/api/warehouse/set-default/${row.id}`)
    ElMessage.success('设置成功')
    fetchWarehouseList()
  } catch (error) {
    console.error('设置默认仓库失败:', error)
    ElMessage.error('设置默认仓库失败')
  }
}

// 删除仓库
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确认删除该仓库吗？',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    await axios.delete(`/api/warehouse/delete/${row.id}`)
    ElMessage.success('删除成功')
    fetchWarehouseList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除仓库失败:', error)
      ElMessage.error('删除仓库失败')
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!warehouseFormRef.value) return
  await warehouseFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let response
        if (dialogType.value === 'add') {
          response = await axios.post('/api/warehouse/add', warehouseForm)
        } else {
          response = await axios.put('/api/warehouse/update', warehouseForm)
        }
        
        if (response.data.success) {
          ElMessage.success(dialogType.value === 'add' ? '添加成功' : '更新成功')
          dialogVisible.value = false
          fetchWarehouseList()
        } else {
          ElMessage.error(response.data.message || (dialogType.value === 'add' ? '添加失败' : '更新失败'))
        }
      } catch (error) {
        console.error(dialogType.value === 'add' ? '添加仓库失败:' : '更新仓库失败:', error)
        ElMessage.error(dialogType.value === 'add' ? '添加仓库失败' : '更新仓库失败')
      }
    }
  })
}

// 分页方法
const handleSizeChange = (val) => {
  pageSize.value = val
}

const handleCurrentChange = (val) => {
  currentPage.value = val
}

// 初始化仓库地图
const initWarehouseMap = async () => {
  try {
    const AMap = await AMapLoader.load({
      key: '4c86769f978d78182977d850e70cad28',
      version: '2.0',
      plugins: ['AMap.Geolocation']
    })

    // 创建地图实例
    warehouseMap = new AMap.Map('warehouse-map', {
      zoom: 12,
      center: [116.397428, 39.90923],
      viewMode: '2D',
      resizeEnable: true
    })

    // 添加点击事件，获取点击位置的坐标
    warehouseMap.on('click', (e) => {
      const lnglat = e.lnglat
      warehouseForm.longitude = lnglat.getLng()
      warehouseForm.latitude = lnglat.getLat()
      
      // 更新标记位置
      if (warehouseMarker) {
        warehouseMarker.setPosition(lnglat)
      } else {
        warehouseMarker = new AMap.Marker({
          position: lnglat,
          map: warehouseMap
        })
      }
      
      // 逆地理编码获取地址
      AMap.plugin('AMap.Geocoder', () => {
        const geocoder = new AMap.Geocoder()
        geocoder.getAddress(lnglat, (status, result) => {
          if (status === 'complete' && result.regeocode) {
            warehouseForm.address = result.regeocode.formattedAddress
          }
        })
      })
    })
  } catch (error) {
    console.error('地图初始化失败:', error)
    ElMessage.error('地图加载失败')
  }
}

// 获取当前位置
const handleLocate = () => {
  if (!warehouseMap) return
  
  AMap.plugin('AMap.Geolocation', () => {
    const geolocation = new AMap.Geolocation({
      enableHighAccuracy: true, // 是否使用高精度定位，默认:true
      timeout: 10000, // 超过10秒后停止定位，默认：5s
      buttonPosition: 'RB', // 定位按钮的停靠位置
      buttonOffset: new AMap.Pixel(10, 20), // 定位按钮与设置的停靠位置的偏移量，默认：Pixel(10, 20)
      zoomToAccuracy: true, // 定位成功后是否自动调整地图视野到定位点
    })
    
    warehouseMap.addControl(geolocation)
    
    geolocation.getCurrentPosition((status, result) => {
      if (status === 'complete') {
        const lnglat = result.position
        warehouseForm.longitude = lnglat.getLng()
        warehouseForm.latitude = lnglat.getLat()
        
        // 更新标记位置
        if (warehouseMarker) {
          warehouseMarker.setPosition(lnglat)
        } else {
          warehouseMarker = new AMap.Marker({
            position: lnglat,
            map: warehouseMap
          })
        }
        
        // 填充地址
        if (result.formattedAddress) {
          warehouseForm.address = result.formattedAddress
        }
        
        ElMessage.success('定位成功')
      } else {
        ElMessage.error('定位失败：' + result.message)
      }
    })
  })
}

// 组件挂载时加载数据
onMounted(() => {
  fetchWarehouseList()
})
</script>

<style lang="scss" scoped>
@import '@/styles/common.scss';

/* 页面特定样式 */
.dialog-footer {
  padding-top: 20px;
  text-align: right;
}

/* 地图样式 */
.map-container {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.warehouse-map {
  width: 100%;
  height: 300px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}
</style>
