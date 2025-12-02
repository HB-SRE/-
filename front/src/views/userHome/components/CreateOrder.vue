<template>
  <div class="create-order-container">
    <h2 class="page-title">创建订单</h2>
    <el-form :model="orderForm" :rules="rules" ref="orderFormRef" label-width="120px">
      <el-form-item label="订单编号">
        <el-input v-model="orderForm.orderNo" disabled>
          <template #append>
            <el-button :icon="Refresh" @click="generateOrderNo">重新生成</el-button>
          </template>
        </el-input>
        <div class="order-no-hint">订单编号将自动生成，您也可以点击重新生成</div>
      </el-form-item>
      
      <el-form-item label="收件人姓名" prop="receiverName">
        <el-input v-model="orderForm.receiverName" placeholder="请输入收件人姓名" />
      </el-form-item>
      
      <el-form-item label="收件人电话" prop="receiverPhone">
        <el-input v-model="orderForm.receiverPhone" placeholder="请输入收件人电话" />
      </el-form-item>
      
      <el-form-item label="收件地址" prop="receiverAddress">
        <div class="address-input-wrapper">
          <el-input 
            id="address-input"
            v-model="orderForm.receiverAddress" 
            placeholder="请输入收件地址，支持自动补全"
            clearable
          />
          <div class="address-actions">
            <el-button 
              type="primary" 
              size="small"
              @click="getCurrentLocation"
              :loading="locating"
            >
              <el-icon><Location /></el-icon>
              {{ locating ? '定位中...' : '获取当前位置' }}
            </el-button>
            <el-button 
              type="success" 
              size="small"
              @click="showMapDialog = true"
            >
              <el-icon><Map /></el-icon>
              地图选择
            </el-button>
          </div>
        </div>
      </el-form-item>
      
      <el-form-item label="货物名称" prop="goodsName">
        <el-input v-model="orderForm.goodsName" placeholder="请输入货物名称" />
      </el-form-item>
      
      <el-form-item label="货物重量(kg)" prop="goodsWeight">
        <el-input-number v-model="orderForm.goodsWeight" :min="0.1" :step="0.1" />
      </el-form-item>
      
      <el-form-item label="运费金额(元)" prop="amount">
        <el-input-number v-model="orderForm.amount" :min="0.01" :step="0.01" :precision="2" />
        <div class="order-no-hint">请输入运费金额（用于支付）</div>
      </el-form-item>
      
      <el-form-item label="备注">
        <el-input 
          v-model="orderForm.remark" 
          type="textarea" 
          :rows="2"
          placeholder="选填，其他需要说明的信息"
        />
      </el-form-item>
      
      <el-form-item>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ submitting ? '提交中...' : '提交订单并支付' }}
        </el-button>
        <el-button @click="handleReset" :disabled="submitting">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 地图选择对话框 -->
    <el-dialog
      v-model="showMapDialog"
      title="在地图上选择收货地址"
      width="900px"
      :close-on-click-modal="false"
    >
      <div class="map-dialog-content">
        <!-- 地图容器 -->
        <div id="order-map-container" class="order-map-container"></div>

        <!-- 选中的地址信息 -->
        <div v-if="selectedAddress" class="selected-address-info">
          <el-alert
            type="success"
            :closable="false"
          >
            <template #default>
              <div><strong>选中地址:</strong> {{ selectedAddress }}</div>
              <div style="margin-top: 5px; font-size: 12px; color: #909399;">
                经度: {{ selectedLng }}, 纬度: {{ selectedLat }}
              </div>
            </template>
          </el-alert>
        </div>

        <div class="map-tips">
          <el-icon><InfoFilled /></el-icon>
          提示：点击地图上的任意位置选择收货地址
        </div>
      </div>

      <template #footer>
        <el-button @click="showMapDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmAddress" :disabled="!selectedAddress">
          确认使用此地址
        </el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, onBeforeUnmount, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Location, Search, InfoFilled, Map } from '@element-plus/icons-vue'
import axios from 'axios'
import AMapLoader from '@amap/amap-jsapi-loader'

const orderFormRef = ref()
const submitting = ref(false)

const orderForm = reactive({
  orderNo: '',
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  recipientLng: null, // 收件地址经度
  recipientLat: null, // 收件地址纬度
  goodsName: '',
  goodsWeight: 1,
  amount: 10.00, // 默认运费10元
  remark: ''
})

// 地图相关
const showMapDialog = ref(false)
const orderMap = ref(null)
const orderMarker = ref(null)
const selectedAddress = ref('')
const selectedLng = ref(null)
const selectedLat = ref(null)
const searchKeyword = ref('')
const searching = ref(false)
const locating = ref(false)
let autoComplete = null
let geolocation = null

/**
 * 生成唯一的订单编号
 * 格式: ORD + 年月日 + 时分秒 + 3位随机数
 * 例如: ORD20251013143025123
 */
const generateOrderNo = () => {
  const now = new Date()
  
  // 获取年月日时分秒
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  
  // 生成3位随机数
  const random = String(Math.floor(Math.random() * 1000)).padStart(3, '0')
  
  // 组合订单编号
  const orderNo = `ORD${year}${month}${day}${hours}${minutes}${seconds}${random}`
  
  orderForm.orderNo = orderNo
  
  console.log('生成订单编号:', orderNo)
  return orderNo
}

// 组件挂载时自动生成订单编号和初始化地图功能
onMounted(async () => {
  generateOrderNo()
  await initAddressInput()
})

const rules = {
  receiverName: [
    { required: true, message: '请输入收件人姓名', trigger: 'blur' }
  ],
  receiverPhone: [
    { required: true, message: '请输入收件人电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  receiverAddress: [
    { required: true, message: '请输入收件地址', trigger: 'blur' }
  ],
  goodsName: [
    { required: true, message: '请输入货物名称', trigger: 'blur' }
  ],
  goodsWeight: [
    { required: true, message: '请输入货物重量', trigger: 'blur' }
  ],
  amount: [
    { required: true, message: '请输入运费金额', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  if (!orderFormRef.value) return
  
  await orderFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      
      try {
        // 准备提交的订单数据（匹配后端Orders实体类）
        const orderData = {
          orderNumber: orderForm.orderNo,        // 订单编号
          recipientName: orderForm.receiverName, // 收件人姓名
          recipientPhone: orderForm.receiverPhone, // 收件人电话
          address: orderForm.receiverAddress,    // 收件地址
          recipientLng: orderForm.recipientLng,  // 收件地址经度
          recipientLat: orderForm.recipientLat,  // 收件地址纬度
          status: '待支付'                       // 订单状态改为待支付
        }
        
        console.log('提交订单数据:', orderData)
        
        // 1. 先创建订单
        const orderResponse = await axios.post('/api/sugar/orders/add', orderData)
        console.log('订单创建响应:', orderResponse.data)
        
        ElMessage.success('订单创建成功，正在创建支付记录...')
        
        // 2. 创建支付记录
        const paymentCreateData = {
          orderId: null, // 暂时为null，后端会处理
          orderNumber: orderForm.orderNo,
          amount: orderForm.amount ? orderForm.amount.toFixed(2) : '0.00',
          paymentMethod: 'ALIPAY'
        }
        
        console.log('创建支付记录:', paymentCreateData)
        console.log('当前用户token:', localStorage.getItem('token') || sessionStorage.getItem('token'))
        
        const paymentCreateResponse = await axios.post('/api/payment/create', paymentCreateData)
        console.log('支付记录创建响应:', paymentCreateResponse.data)
        
        if (paymentCreateResponse.data.code !== 200) {
          ElMessage.error('创建支付记录失败：' + (paymentCreateResponse.data.message || paymentCreateResponse.data.msg || '未知错误'))
          return
        }
        
        ElMessage.success('支付记录创建成功，正在跳转到支付页面...')
        
        // 3. 调用支付接口
        const paymentData = {
          orderNo: orderForm.orderNo,
          totalAmount: orderForm.amount.toFixed(2),
          subject: `物流订单-${orderForm.orderNo}` // 使用订单号而不是货物名称
        }
        
        console.log('发起支付请求:', paymentData)
        
        const payResponse = await axios.post('/api/alipay/pay', null, {
          params: paymentData
        })
        
        console.log('支付响应:', payResponse.data)
        
        if (payResponse.data.code === 200) {
          // 获取支付表单HTML
          const payForm = payResponse.data.form
          
          // 创建一个临时div来存放支付表单
          const div = document.createElement('div')
          div.innerHTML = payForm
          document.body.appendChild(div)
          
          // 获取支付表单（支付宝返回的表单）
          const alipayForm = div.querySelector('form')
          
          if (alipayForm) {
            // 提交支付宝表单
            alipayForm.submit()
            
            // 提示用户
            ElMessage.success({
              message: '正在跳转到支付宝支付页面，请完成支付',
              duration: 3000
            })
            
            // 清理临时div和重置表单
            setTimeout(() => {
              document.body.removeChild(div)
              handleReset()
            }, 1000)
          } else {
            ElMessage.error('支付表单格式错误')
            document.body.removeChild(div)
          }
        } else {
          ElMessage.error('支付页面生成失败：' + payResponse.data.message)
        }
        
      } catch (error) {
        console.error('创建订单或支付失败:', error)
        
        // 显示错误消息
        if (error.response) {
          ElMessage.error(`操作失败：${error.response.data.message || '服务器错误'}`)
        } else if (error.request) {
          ElMessage.error('网络连接失败，请检查网络后重试')
        } else {
          ElMessage.error('操作失败，请稍后重试')
        }
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleReset = () => {
  orderFormRef.value?.resetFields()
  // 重置后重新生成订单编号
  generateOrderNo()
}

// 初始化地址输入自动补全
const initAddressInput = async () => {
  try {
    const AMap = await AMapLoader.load({
      key: '4c86769f978d78182977d850e70cad28',
      version: '2.0',
      plugins: ['AMap.AutoComplete', 'AMap.Geolocation', 'AMap.Geocoder']
    })

    // 等待DOM渲染
    await nextTick()

    // 初始化自动补全
    autoComplete = new AMap.AutoComplete({
      input: 'address-input',
      citylimit: false
    })

    // 监听选择事件
    autoComplete.on('select', (e) => {
      if (e.poi && e.poi.name) {
        const address = e.poi.district + e.poi.address + e.poi.name
        orderForm.receiverAddress = address
        console.log('选中地址:', address)
      }
    })

    // 初始化定位服务
    geolocation = new AMap.Geolocation({
      enableHighAccuracy: true,
      timeout: 10000,
      buttonPosition: 'RB',
      buttonOffset: new AMap.Pixel(10, 20),
      zoomToAccuracy: true
    })

    console.log('地址输入功能初始化成功')
  } catch (error) {
    console.error('初始化地址输入失败:', error)
  }
}

// 获取当前位置
const getCurrentLocation = () => {
  if (!geolocation) {
    ElMessage.error('定位服务未初始化')
    return
  }

  locating.value = true

  geolocation.getCurrentPosition((status, result) => {
    locating.value = false
    
    if (status === 'complete') {
      const address = result.formattedAddress
      const lng = result.position.getLng()
      const lat = result.position.getLat()
      
      orderForm.receiverAddress = address
      orderForm.recipientLng = lng
      orderForm.recipientLat = lat
      
      ElMessage.success('定位成功')
      console.log('当前位置:', address, '经度:', lng, '纬度:', lat)
    } else {
      console.error('定位失败:', result)
      ElMessage.error('定位失败，请手动输入地址')
    }
  })
}

// 监听地图对话框打开，初始化地图
watch(showMapDialog, async (newVal) => {
  if (newVal && !orderMap.value) {
    await initOrderMap()
  }
})

// 初始化订单地图
const initOrderMap = async () => {
  try {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    // 重新加载AMap
    const AMap = await AMapLoader.load({
      key: '4c86769f978d78182977d850e70cad28',
      version: '2.0',
      plugins: ['AMap.PlaceSearch', 'AMap.CitySearch']
    })

    // 创建地图实例
    orderMap.value = new AMap.Map('order-map-container', {
      zoom: 15,
      center: [116.397428, 39.90923],
      viewMode: '2D',
      resizeEnable: true,
      mapStyle: 'amap://styles/normal'
    })

    // 创建地点搜索实例(用于周边搜索)
    const placeSearch = new AMap.PlaceSearch({
      pageSize: 1,
      pageIndex: 1
    })

    // 地图点击事件
    orderMap.value.on('click', (e) => {
      const lng = e.lnglat.getLng()
      const lat = e.lnglat.getLat()
      
      console.log('点击位置:', lng, lat)
      
      // 使用周边搜索获取附近的POI
      placeSearch.searchNearBy('', [lng, lat], 200, (status, result) => {
        console.log('周边搜索状态:', status)
        console.log('周边搜索结果:', result)
        
        if (status === 'complete' && result.poiList && result.poiList.pois && result.poiList.pois.length > 0) {
          const poi = result.poiList.pois[0]
          // 构建地址
          const address = (poi.pname || '') + (poi.cityname || '') + (poi.adname || '') + 
                         (poi.address || '') + (poi.name || '')
          console.log('获取到地址:', address)
          updateSelectedAddress(address, lng, lat)
          ElMessage.success('地址选择成功')
        } else {
          // 如果周边搜索失败,使用经纬度作为地址
          const simpleAddress = `经度:${lng.toFixed(6)}, 纬度:${lat.toFixed(6)}`
          console.log('使用坐标作为地址:', simpleAddress)
          updateSelectedAddress(simpleAddress, lng, lat)
          ElMessage.warning('已选择该位置，建议手动完善地址信息')
        }
      })
    })

    console.log('地图初始化成功')
    ElMessage.success('地图加载成功，请点击地图选择地址')
  } catch (error) {
    console.error('地图初始化失败:', error)
    ElMessage.error('地图加载失败: ' + error.message)
  }
}

// 更新选中的地址
const updateSelectedAddress = (address, lng, lat) => {
  selectedAddress.value = address
  selectedLng.value = Number(lng).toFixed(6)
  selectedLat.value = Number(lat).toFixed(6)

  // 移除旧标记
  if (orderMarker.value) {
    orderMap.value.remove(orderMarker.value)
  }

  // 添加新标记
  const AMap = window.AMap
  orderMarker.value = new AMap.Marker({
    position: [lng, lat],
    title: address
  })
  orderMap.value.add(orderMarker.value)
  orderMap.value.setCenter([lng, lat])
}

// 确认使用选中的地址
const confirmAddress = () => {
  if (selectedAddress.value) {
    orderForm.receiverAddress = selectedAddress.value
    showMapDialog.value = false
    ElMessage.success('地址已选择')
  }
}

// 清理地图资源
onBeforeUnmount(() => {
  if (orderMap.value) {
    orderMap.value.destroy()
  }
})


</script>

<style scoped>
.create-order-container {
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

.order-no-hint {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

/* 地址输入样式 */
.address-input-wrapper {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.address-actions {
  display: flex;
  gap: 10px;
}

/* 地图对话框样式 */
.map-dialog-content {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.address-search {
  width: 100%;
}

.order-map-container {
  width: 100%;
  height: 500px;
  border-radius: 4px;
  overflow: hidden;
}

.selected-address-info {
  margin-top: 10px;
}

.map-tips {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px;
  background-color: #f4f4f5;
  border-radius: 4px;
  color: #606266;
  font-size: 14px;
}

.map-tips .el-icon {
  color: #409eff;
  font-size: 16px;
}
</style>
