import { request } from '@/utils/request.js'

export function wechatLogin(code) {
  return request({
    url: '/api/customer/auth/wechat-login',
    method: 'POST',
    data: {
      code
    }
  })
}

export function getCurrentCustomer() {
  return request({
    url: '/api/customer/auth/me'
  })
}

