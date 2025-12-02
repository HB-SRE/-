import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../layout/Layout.vue'
import {
  getUserDataFromStorage,
  clearUserStorageData,
  isTokenExpired,
  hasPermission
} from '@/utils/dataFormat.js'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/user/home',
    name: 'UserHome',
    component: () => import('../views/userHome/UserHome.vue'),
    meta: { title: '用户首页', requireAuth: true }
  },
  {
    path: '/dashboard',
    component: Layout,
    redirect: '/dashboard/index',
    children: [
      {
        path: 'index',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '首页', requireAuth: true }
      }
    ]
  },
  {
    path: '/user',
    component: Layout,
    children: [
      {
        path: 'list',
        name: 'UserList',
        component: () => import('../views/user/UserList.vue'),
        meta: { title: '用户信息管理', requireAuth: true }
      }
    ]
  },
  {
    path: '/order',
    component: Layout,
    children: [
      {
        path: 'list',
        name: 'OrderList',
        component: () => import('../views/order/OrderList.vue'),
        meta: { title: '订单管理', requireAuth: true }
      }
    ]
  },
  {
    path: '/employee',
    component: Layout,
    children: [
      {
        path: 'list',
        name: 'EmployeeList',
        component: () => import('../views/employee/EmployeeList.vue'),
        meta: { title: '员工管理', requireAuth: true }
      }
    ]
  },
  {
    path: '/vehicle',
    component: Layout,
    children: [
      {
        path: 'list',
        name: 'VehicleList',
        component: () => import('../views/vehicle/VehicleList.vue'),
        meta: { title: '车辆管理', requireAuth: true }
      }
    ]
  },
  {
    path: '/logistics',
    component: Layout,
    children: [
      {
        path: 'list',
        name: 'LogisticsList',
        component: () => import('../views/logistics/LogisticsList.vue'),
        meta: { title: '物流信息管理', requireAuth: true }
      }
    ]
  },
  { path: '/analysis', component: Layout, children: [{ path: 'list', name: 'Analysis', component: () => import('../views/analysis/AnalysisList.vue'), meta: { title: '指标分析', requireAuth: true } }] },
  {
    path: '/logs',
    component: Layout,
    children: [
      {
        path: 'list',
        name: 'LogsList',
        component: () => import('../views/logs/LogsList.vue'),
        meta: { title: '日志管理', requireAuth: true }
      }
    ]
  },
  {
    path: '/warehouse',
    component: Layout,
    children: [
      {
        path: 'list',
        name: 'WarehouseList',
        component: () => import('../views/warehouse/WarehouseList.vue'),
        meta: { title: '仓库管理', requireAuth: true }
      }
    ]
  },
  {
    path: '/path-planning',
    component: Layout,
    children: [
      {
        path: 'visualize',
        name: 'PathPlanningVisualize',
        component: () => import('../views/path-planning/PathPlanningVisualize.vue'),
        meta: { title: '路径规划可视化', requireAuth: true }
      }
    ]
  },

  {
    path: '/bigdata',
    component: Layout,
    children: [
      {
        path: 'view',
        name: 'BigDataView',
        component: () => import('../views/bigdata/BigDataView.vue'),
        meta: { title: '大数据展示', requireAuth: true }
      },
      {
        path: 'screen',
        name: 'BigDataScreen',
        component: () => import('../views/bigdata/BigScreen.vue'),
        meta: { title: '大数据大屏', requireAuth: true }
      },
      {
        path: 'smart',
        name: 'SmartForecastScreen',
        component: () => import('../views/bigdata/SmartForecastScreen.vue'),
        meta: { title: '智慧预测分析平台', requireAuth: true }
      },
      {
        path: 'analysis',
        name: 'LogisticsAnalysisScreen',
        component: () => import('../views/bigdata/LogisticsAnalysisScreen.vue'),
        meta: { title: '物流运营总分析', requireAuth: true }
      },
      {
        path: 'order',
        name: 'OrderAnalysisScreen',
        component: () => import('../views/bigdata/OrderAnalysisScreen.vue'),
        meta: { title: '物流订单分析', requireAuth: true }
      }
    ]
  }

]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 导航守卫
router.beforeEach(async (to, from, next) => {
  try {
    // 使用工具函数获取用户数据
    const userData = getUserDataFromStorage()
    const { token, role, loginTimestamp } = userData

    console.log('路由守卫 - 目标路径:', to.path, '用户角色:', role, '有token:', !!token)

    // 如果是登录页或注册页
    if (to.path === '/login' || to.path === '/register') {
      if (token && !isTokenExpired(loginTimestamp)) {
        // 已登录且token未过期，根据角色跳转到相应页面
        console.log('已登录用户访问登录页，重定向到首页')
        if (role === 'ADMIN') {
          next('/dashboard/index')
        } else {
          next('/user/home')
        }
      } else {
        // 未登录或token已过期，清除数据并允许访问登录页
        if (token && isTokenExpired(loginTimestamp)) {
          clearUserStorageData()
        }
        next()
      }
      return
    }

    // 其他页面需要验证登录状态
    if (!token) {
      console.log('未登录，重定向到登录页')
      next('/login')
      return
    }

    // 检查token是否过期
    if (isTokenExpired(loginTimestamp)) {
      console.log('Token已过期，清除用户数据')
      clearUserStorageData()
      next('/login')
      return
    }

    // 角色权限检查
    const adminPaths = ['/dashboard', '/user/list', '/order', '/employee', '/vehicle', '/logistics', '/logs', '/bigdata']
    const requiresAdmin = adminPaths.some(path => to.path.startsWith(path))

    if (requiresAdmin) {
      // 检查管理员权限
      if (!hasPermission(role, 'dashboard:view')) {
        // 非管理员用户尝试访问管理员页面，跳转到用户首页
        console.log('用户无管理员权限，跳转到用户首页')
        next('/user/home')
        return
      }
    }

    // 验证通过，允许访问
    console.log('路由守卫验证通过，允许访问:', to.path)
    next()

  } catch (error) {
    console.error('路由守卫验证失败:', error)
    // 验证失败，清除本地存储并跳转到登录页
    clearUserStorageData()
    next('/login')
  }
})

export default router
