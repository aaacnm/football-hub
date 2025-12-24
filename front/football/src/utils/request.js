import axios from 'axios'
import { ElMessage } from 'element-plus'
import i18n from '@/locales'

const t = (key, params) => i18n.global.t(key, params)

// 创建axios实例
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 30000,  // 增加到30秒，减少超时失败
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 从localStorage获取token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求错误：', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    
    // 检查响应格式
    // 如果响应有code属性，说明是标准Result格式
    if (res && typeof res === 'object' && 'code' in res) {
            // 如果返回的状态码为200，说明接口请求成功
      if (res.code === 200) {
        return res.data
      } else {
        // 否则的话抛出错误
        ElMessage.error(res.msg || t('messages.requestFailed'))
        return Promise.reject(new Error(res.msg || t('messages.requestFailed')))
      }
    } else {
      // 如果响应没有code属性，说明是直接返回的数据，直接返回
      return res
    }
  },
  error => {
    console.error('响应错误：', error)

    if (error.response) {
      const { status, data } = error.response
      console.error(`HTTP ${status}:`, data)

      switch (status) {
        case 401:
          ElMessage.error(data?.msg || t('messages.unauthorized'))
          // 清除认证信息
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          // 跳转到登录页
          if (window.location.pathname !== '/login') {
            window.location.href = '/login'
          }
          break
        case 403:
          ElMessage.error(data?.msg || t('messages.forbidden'))
          break
        case 404:
          ElMessage.error(t('messages.notFound'))
          break
        case 500:
          ElMessage.error(data?.msg || t('messages.serverError'))
          break
        default:
          ElMessage.error(data?.msg || t('messages.requestFailedWithStatus', { status }))
      }
    } else {
      ElMessage.error(t('messages.networkError'))
    }

    return Promise.reject(error)
  }
)

export default request



