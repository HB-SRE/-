/**
 * 前端数据格式验证和处理工具
 * 用于确保前后端数据格式一致性
 */

/**
 * 验证登录响应数据格式
 * @param {Object} responseData 后端返回的响应数据
 * @returns {Object} 验证和格式化后的数据
 */
export function validateLoginResponse(responseData) {
    if (!responseData || typeof responseData !== 'object') {
        throw new Error('登录响应数据格式错误')
    }

    // 确保必需字段存在
    const requiredFields = ['username', 'role', 'token', 'userId', 'loginTimestamp']
    for (const field of requiredFields) {
        if (responseData[field] === undefined || responseData[field] === null) {
            console.warn(`登录响应缺少必需字段: ${field}`)
        }
    }

    return {
        username: safeString(responseData.username),
        role: safeString(responseData.role),
        token: safeString(responseData.token),
        userId: safeNumber(responseData.userId),
        loginTimestamp: safeNumber(responseData.loginTimestamp),
        redirectPath: safeString(responseData.redirectPath),
        message: safeString(responseData.message),
        permissions: Array.isArray(responseData.permissions) ? responseData.permissions : []
    }
}

/**
 * 格式化登录请求数据
 * @param {Object} loginForm 登录表单数据
 * @returns {Object} 格式化后的请求数据
 */
export function formatLoginRequest(loginForm) {
    if (!loginForm) {
        throw new Error('登录表单数据不能为空')
    }

    // 验证必需字段
    if (!loginForm.username || !loginForm.password) {
        throw new Error('用户名和密码不能为空')
    }

    return {
        username: String(loginForm.username).trim(),
        password: String(loginForm.password).trim()
    }
}

/**
 * 验证用户存储数据
 * @param {Object} userData 要存储的用户数据
 * @returns {Object} 验证后的用户数据
 */
export function validateUserStorageData(userData) {
    if (!userData) {
        return {
            token: '',
            username: '',
            role: '',
            userId: '',
            loginTimestamp: ''
        }
    }

    return {
        token: safeString(userData.token),
        username: safeString(userData.username),
        role: safeString(userData.role),
        userId: safeString(userData.userId),
        loginTimestamp: safeString(userData.loginTimestamp)
    }
}

/**
 * 从localStorage安全地获取用户数据
 * @returns {Object} 用户数据对象
 */
export function getUserDataFromStorage() {
    try {
        return {
            token: localStorage.getItem('token') || '',
            username: localStorage.getItem('username') || '',
            role: localStorage.getItem('role') || '',
            userId: localStorage.getItem('userId') || '',
            loginTimestamp: localStorage.getItem('loginTimestamp') || ''
        }
    } catch (error) {
        console.error('获取用户存储数据失败:', error)
        return {
            token: '',
            username: '',
            role: '',
            userId: '',
            loginTimestamp: ''
        }
    }
}

/**
 * 安全地存储用户数据到localStorage
 * @param {Object} userData 用户数据
 */
export function setUserDataToStorage(userData) {
    try {
        const validatedData = validateUserStorageData(userData)

        Object.keys(validatedData).forEach(key => {
            localStorage.setItem(key, validatedData[key])
        })
    } catch (error) {
        console.error('存储用户数据失败:', error)
    }
}

/**
 * 清除用户存储数据
 */
export function clearUserStorageData() {
    try {
        const keys = ['token', 'username', 'role', 'userId', 'loginTimestamp']
        keys.forEach(key => {
            localStorage.removeItem(key)
        })
    } catch (error) {
        console.error('清除用户数据失败:', error)
    }
}

/**
 * 检查token是否过期
 * @param {string|number} loginTimestamp 登录时间戳
 * @returns {boolean} true-已过期，false-未过期
 */
export function isTokenExpired(loginTimestamp) {
    if (!loginTimestamp) {
        return true
    }

    try {
        const timestamp = Number(loginTimestamp)
        const now = Date.now()
        const oneHour = 60 * 60 * 1000 // 1小时

        return (now - timestamp) > oneHour
    } catch (error) {
        console.error('检查token过期状态失败:', error)
        return true
    }
}

/**
 * 验证用户权限
 * @param {string} role 用户角色
 * @param {string} requiredPermission 需要的权限
 * @returns {boolean} true-有权限，false-无权限
 */
export function hasPermission(role, requiredPermission) {
    const rolePermissions = {
        'ADMIN': [
            'dashboard:view',
            'user:manage',
            'order:manage',
            'employee:manage',
            'vehicle:manage',
            'logistics:manage',
            'logs:view',
            'bigdata:view',
            'analysis:view'
        ],
        'USER': [
            'analysis:view'
        ]
    }

    const permissions = rolePermissions[role] || []
    return permissions.includes(requiredPermission)
}

/**
 * 根据角色获取默认跳转路径
 * @param {string} role 用户角色
 * @returns {string} 跳转路径
 */
export function getDefaultRedirectPath(role) {
    switch (role) {
        case 'ADMIN':
            return '/dashboard/index'
        case 'USER':
            return '/analysis/list'
        default:
            return '/login'
    }
}

/**
 * 验证表单数据
 * @param {Object} formData 表单数据
 * @param {Object} rules 验证规则
 * @returns {Object} 验证结果 {valid: boolean, errors: string[]}
 */
export function validateFormData(formData, rules) {
    const errors = []

    Object.keys(rules).forEach(field => {
        const rule = rules[field]
        const value = formData[field]

        // 必需字段验证
        if (rule.required && (!value || String(value).trim() === '')) {
            errors.push(rule.message || `${field}不能为空`)
            return
        }

        // 长度验证
        if (value && rule.minLength && String(value).length < rule.minLength) {
            errors.push(`${field}长度不能少于${rule.minLength}位`)
        }

        if (value && rule.maxLength && String(value).length > rule.maxLength) {
            errors.push(`${field}长度不能超过${rule.maxLength}位`)
        }

        // 正则验证
        if (value && rule.pattern && !rule.pattern.test(String(value))) {
            errors.push(rule.patternMessage || `${field}格式不正确`)
        }

        // 自定义验证
        if (value && rule.validator && typeof rule.validator === 'function') {
            const result = rule.validator(value)
            if (result !== true) {
                errors.push(result || `${field}验证失败`)
            }
        }
    })

    return {
        valid: errors.length === 0,
        errors
    }
}

/**
 * 格式化错误消息
 * @param {Error|string} error 错误对象或消息
 * @returns {string} 格式化后的错误消息
 */
export function formatErrorMessage(error) {
    if (!error) {
        return '未知错误'
    }

    if (typeof error === 'string') {
        return error
    }

    if (error.response && error.response.data) {
        return error.response.data.msg || error.response.data.message || '服务器错误'
    }

    if (error.message) {
        return error.message
    }

    return '请求失败，请稍后重试'
}

// 工具函数

/**
 * 安全地转换为字符串
 * @param {any} value 要转换的值
 * @returns {string} 字符串值
 */
function safeString(value) {
    if (value === null || value === undefined) {
        return ''
    }
    return String(value).trim()
}

/**
 * 安全地转换为数字
 * @param {any} value 要转换的值
 * @returns {number} 数字值，转换失败返回0
 */
function safeNumber(value) {
    if (value === null || value === undefined) {
        return 0
    }

    const num = Number(value)
    return isNaN(num) ? 0 : num
}

/**
 * 深度克隆对象
 * @param {any} obj 要克隆的对象
 * @returns {any} 克隆后的对象
 */
export function deepClone(obj) {
    if (obj === null || typeof obj !== 'object') {
        return obj
    }

    if (obj instanceof Date) {
        return new Date(obj.getTime())
    }

    if (obj instanceof Array) {
        return obj.map(item => deepClone(item))
    }

    if (typeof obj === 'object') {
        const cloned = {}
        Object.keys(obj).forEach(key => {
            cloned[key] = deepClone(obj[key])
        })
        return cloned
    }

    return obj
}

/**
 * 防抖函数
 * @param {Function} func 要防抖的函数
 * @param {number} delay 延迟时间（毫秒）
 * @returns {Function} 防抖后的函数
 */
export function debounce(func, delay) {
    let timeoutId
    return function (...args) {
        clearTimeout(timeoutId)
        timeoutId = setTimeout(() => func.apply(this, args), delay)
    }
}

/**
 * 节流函数
 * @param {Function} func 要节流的函数
 * @param {number} delay 延迟时间（毫秒）
 * @returns {Function} 节流后的函数
 */
export function throttle(func, delay) {
    let lastCall = 0
    return function (...args) {
        const now = Date.now()
        if (now - lastCall >= delay) {
            lastCall = now
            return func.apply(this, args)
        }
    }
}