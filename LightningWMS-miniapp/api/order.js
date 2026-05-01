import { request } from '@/utils/request.js'

export function getCheckoutInfo(params) {
  return request({
    url: '/api/customer/orders/checkout',
    data: params || {}
  })
}

export function submitOrder(data) {
  return request({
    url: '/api/customer/orders',
    method: 'POST',
    data
  })
}

export function getOrderSummary() {
  return request({
    url: '/api/customer/orders/summary'
  })
}

export function pageOrders(params) {
  return request({
    url: '/api/customer/orders',
    data: params || {}
  })
}

export function getOrderDetail(id) {
  return request({
    url: '/api/customer/orders/' + id
  })
}

export function payOrder(id) {
  return request({
    url: '/api/customer/orders/' + id + '/pay',
    method: 'PUT'
  })
}

export function cancelOrder(id) {
  return request({
    url: '/api/customer/orders/' + id + '/cancel',
    method: 'PUT'
  })
}
