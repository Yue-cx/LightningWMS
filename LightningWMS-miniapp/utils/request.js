import { API_BASE_URL } from '@/config/index.js'
import { clearCustomerSession, getCustomerToken } from '@/utils/session.js'

function buildUrl(url) {
  if (/^https?:\/\//.test(url)) {
    return url
  }
  return API_BASE_URL + url
}

function showError(message) {
  uni.showToast({
    title: message || '操作失败，请稍后重试',
    icon: 'none',
    duration: 2200
  })
}

export function request(options) {
  return new Promise((resolve, reject) => {
    const token = getCustomerToken()
    const header = Object.assign({
      'Content-Type': 'application/json'
    }, options.header || {})

    if (token) {
      header.Authorization = token.startsWith('Bearer ') ? token : 'Bearer ' + token
    }

    uni.request({
      url: buildUrl(options.url),
      method: options.method || 'GET',
      data: options.data || {},
      header,
      success(response) {
        const body = response.data || {}
        const statusCode = response.statusCode

        if (statusCode === 401 || body.code === 401) {
          clearCustomerSession()
          showError('登录已过期，请重新登录')
          reject(body)
          return
        }

        if (statusCode < 200 || statusCode >= 300) {
          showError(body.message || '请求失败，请检查后端服务')
          reject(body)
          return
        }

        if (typeof body.code !== 'undefined' && body.code !== 200) {
          showError(body.message || '业务处理失败')
          reject(body)
          return
        }

        if (Object.prototype.hasOwnProperty.call(body, 'data')) {
          resolve(body.data)
          return
        }
        resolve(body)
      },
      fail(error) {
        showError('无法连接后端服务')
        reject(error)
      }
    })
  })
}

