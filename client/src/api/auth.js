import request from '@/utils/request'

/**
 * 登录API
 * @param {Object} data - 登录表单数据
 * @param {string} data.username - 用户名
 * @param {string} data.password - 密码
 * @returns {Promise} - 返回登录结果的Promise
 */
export const login = (data) => {
  return request({
    url: '/login',
    method: 'post',
    data
  })
}

/**
 * 退出登录API
 * @returns {Promise} - 返回退出登录结果的Promise
 */
export const logout = () => {
  return request({
    url: '/logout',
    method: 'post'
  })
}

/**
 * 获取用户信息API
 * @returns {Promise} - 返回用户信息的Promise
 */
export const getUserInfo = () => {
  return request({
    url: '/user/info',
    method: 'get'
  })
}