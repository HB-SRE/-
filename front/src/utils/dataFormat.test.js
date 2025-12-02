/**
 * 前端数据格式工具测试文件
 * 用于验证数据格式处理的正确性
 */

import {
  validateLoginResponse,
  formatLoginRequest,
  validateUserStorageData,
  getUserDataFromStorage,
  setUserDataToStorage,
  clearUserStorageData,
  isTokenExpired,
  hasPermission,
  getDefaultRedirectPath,
  validateFormData,
  formatErrorMessage
} from './dataFormat.js'

// 模拟localStorage
const mockLocalStorage = {
  store: {},
  getItem(key) {
    return this.store[key] || null
  },
  setItem(key, value) {
    this.store[key] = String(value)
  },
  removeItem(key) {
    delete this.store[key]
  },
  clear() {
    this.store = {}
  }
}

// 在测试环境中替换localStorage
if (typeof window !== 'undefined') {
  Object.defineProperty(window, 'localStorage', {
    value: mockLocalStorage
  })
} else {
  global.localStorage = mockLocalStorage
}

/**
 * 测试登录响应数据验证
 */
function testValidateLoginResponse() {
  console.log('=== 测试登录响应数据验证 ===')
  
  // 测试正常数据
  const normalData = {
    username: 'admin',
    role: 'ADMIN',
    token: 'jwt.token.here',
    userId: 1,
    loginTimestamp: 1703123456789,
    redirectPath: '/dashboard/index',
    message: '登录成功'
  }
  
  try {
    const result = validateLoginResponse(normalData)
    console.log('✅ 正常数据验证通过:', result)
  } catch (error) {
    console.error('❌ 正常数据验证失败:', error.message)
  }
  
  // 测试缺失字段
  const incompleteData = {
    username: 'user',
    role: 'USER'
    // 缺少token等字段
  }
  
  try {
    const result = validateLoginResponse(incompleteData)
    console.log('⚠️ 不完整数据验证结果:', result)
  } catch (error) {
    console.error('❌ 不完整数据验证失败:', error.message)
  }
  
  // 测试null数据
  try {
    validateLoginResponse(null)
    console.log('❌ null数据应该抛出异常')
  } catch (error) {
    console.log('✅ null数据正确抛出异常:', error.message)
  }
}

/**
 * 测试登录请求格式化
 */
function testFormatLoginRequest() {
  console.log('\n=== 测试登录请求格式化 ===')
  
  // 测试正常表单数据
  const normalForm = {
    username: '  admin  ',
    password: '  admin123  '
  }
  
  try {
    const result = formatLoginRequest(normalForm)
    console.log('✅ 正常表单格式化:', result)
  } catch (error) {
    console.error('❌ 正常表单格式化失败:', error.message)
  }
  
  // 测试空数据
  try {
    formatLoginRequest({})
    console.log('❌ 空数据应该抛出异常')
  } catch (error) {
    console.log('✅ 空数据正确抛出异常:', error.message)
  }
}

/**
 * 测试用户数据存储
 */
function testUserDataStorage() {
  console.log('\n=== 测试用户数据存储 ===')
  
  // 清除之前的数据
  clearUserStorageData()
  
  const userData = {
    token: 'test.jwt.token',
    username: 'testuser',
    role: 'USER',
    userId: 123,
    loginTimestamp: Date.now()
  }
  
  // 测试存储
  setUserDataToStorage(userData)
  console.log('✅ 用户数据已存储')
  
  // 测试获取
  const retrievedData = getUserDataFromStorage()
  console.log('✅ 获取的用户数据:', retrievedData)
  
  // 验证数据一致性
  const isConsistent = 
    retrievedData.token === userData.token &&
    retrievedData.username === userData.username &&
    retrievedData.role === userData.role &&
    retrievedData.userId === String(userData.userId) &&
    retrievedData.loginTimestamp === String(userData.loginTimestamp)
  
  console.log(isConsistent ? '✅ 数据一致性验证通过' : '❌ 数据一致性验证失败')
  
  // 测试清除
  clearUserStorageData()
  const clearedData = getUserDataFromStorage()
  const isCleared = Object.values(clearedData).every(value => value === '')
  console.log(isCleared ? '✅ 数据清除验证通过' : '❌ 数据清除验证失败')
}

/**
 * 测试Token过期检查
 */
function testTokenExpiration() {
  console.log('\n=== 测试Token过期检查 ===')
  
  const now = Date.now()
  const oneHourAgo = now - (60 * 60 * 1000)
  const thirtyMinutesAgo = now - (30 * 60 * 1000)
  
  const tests = [
    { timestamp: now, expected: false, desc: '当前时间' },
    { timestamp: thirtyMinutesAgo, expected: false, desc: '30分钟前' },
    { timestamp: oneHourAgo, expected: true, desc: '1小时前' },
    { timestamp: '', expected: true, desc: '空时间戳' },
    { timestamp: null, expected: true, desc: 'null时间戳' },
    { timestamp: 'invalid', expected: true, desc: '无效时间戳' }
  ]
  
  tests.forEach(test => {
    const result = isTokenExpired(test.timestamp)
    const status = result === test.expected ? '✅' : '❌'
    console.log(`${status} ${test.desc}: ${result} (期望: ${test.expected})`)
  })
}

/**
 * 测试权限验证
 */
function testPermissionValidation() {
  console.log('\n=== 测试权限验证 ===')
  
  const tests = [
    { role: 'ADMIN', permission: 'dashboard:view', expected: true },
    { role: 'ADMIN', permission: 'user:manage', expected: true },
    { role: 'ADMIN', permission: 'analysis:view', expected: true },
    { role: 'USER', permission: 'dashboard:view', expected: false },
    { role: 'USER', permission: 'analysis:view', expected: true },
    { role: 'GUEST', permission: 'analysis:view', expected: false },
    { role: '', permission: 'analysis:view', expected: false }
  ]
  
  tests.forEach(test => {
    const result = hasPermission(test.role, test.permission)
    const status = result === test.expected ? '✅' : '❌'
    console.log(`${status} ${test.role} -> ${test.permission}: ${result} (期望: ${test.expected})`)
  })
}

/**
 * 测试默认跳转路径
 */
function testDefaultRedirectPath() {
  console.log('\n=== 测试默认跳转路径 ===')
  
  const tests = [
    { role: 'ADMIN', expected: '/dashboard/index' },
    { role: 'USER', expected: '/analysis/list' },
    { role: 'GUEST', expected: '/login' },
    { role: '', expected: '/login' },
    { role: null, expected: '/login' }
  ]
  
  tests.forEach(test => {
    const result = getDefaultRedirectPath(test.role)
    const status = result === test.expected ? '✅' : '❌'
    console.log(`${status} ${test.role || 'null'} -> ${result} (期望: ${test.expected})`)
  })
}

/**
 * 测试表单验证
 */
function testFormValidation() {
  console.log('\n=== 测试表单验证 ===')
  
  const rules = {
    username: {
      required: true,
      minLength: 3,
      maxLength: 20,
      message: '用户名不能为空'
    },
    password: {
      required: true,
      minLength: 6,
      message: '密码不能为空'
    },
    phone: {
      pattern: /^1[3-9]\d{9}$/,
      patternMessage: '手机号格式不正确'
    }
  }
  
  const testCases = [
    {
      data: { username: 'admin', password: 'admin123', phone: '13800138000' },
      desc: '正常数据'
    },
    {
      data: { username: '', password: 'admin123' },
      desc: '用户名为空'
    },
    {
      data: { username: 'admin', password: '123' },
      desc: '密码太短'
    },
    {
      data: { username: 'admin', password: 'admin123', phone: '123' },
      desc: '手机号格式错误'
    }
  ]
  
  testCases.forEach(testCase => {
    const result = validateFormData(testCase.data, rules)
    console.log(`${result.valid ? '✅' : '❌'} ${testCase.desc}:`, result)
  })
}

/**
 * 测试错误消息格式化
 */
function testErrorMessageFormatting() {
  console.log('\n=== 测试错误消息格式化 ===')
  
  const testCases = [
    { error: '简单错误消息', expected: '简单错误消息' },
    { error: new Error('Error对象消息'), expected: 'Error对象消息' },
    { 
      error: { 
        response: { 
          data: { msg: '服务器错误消息' } 
        } 
      }, 
      expected: '服务器错误消息' 
    },
    { error: null, expected: '未知错误' },
    { error: undefined, expected: '未知错误' }
  ]
  
  testCases.forEach((testCase, index) => {
    const result = formatErrorMessage(testCase.error)
    const status = result === testCase.expected ? '✅' : '❌'
    console.log(`${status} 测试${index + 1}: "${result}" (期望: "${testCase.expected}")`)
  })
}

/**
 * 运行所有测试
 */
function runAllTests() {
  console.log('开始运行前端数据格式工具测试...\n')
  
  try {
    testValidateLoginResponse()
    testFormatLoginRequest()
    testUserDataStorage()
    testTokenExpiration()
    testPermissionValidation()
    testDefaultRedirectPath()
    testFormValidation()
    testErrorMessageFormatting()
    
    console.log('\n🎉 所有测试完成！')
  } catch (error) {
    console.error('\n💥 测试过程中发生错误:', error)
  }
}

// 如果在Node.js环境中运行
if (typeof module !== 'undefined' && module.exports) {
  module.exports = {
    runAllTests,
    testValidateLoginResponse,
    testFormatLoginRequest,
    testUserDataStorage,
    testTokenExpiration,
    testPermissionValidation,
    testDefaultRedirectPath,
    testFormValidation,
    testErrorMessageFormatting
  }
}

// 如果在浏览器环境中运行
if (typeof window !== 'undefined') {
  window.dataFormatTests = {
    runAllTests,
    testValidateLoginResponse,
    testFormatLoginRequest,
    testUserDataStorage,
    testTokenExpiration,
    testPermissionValidation,
    testDefaultRedirectPath,
    testFormValidation,
    testErrorMessageFormatting
  }
}

// 自动运行测试（如果直接执行此文件）
if (typeof require !== 'undefined' && require.main === module) {
  runAllTests()
}