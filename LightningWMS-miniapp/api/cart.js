import { request } from '@/utils/request.js'

export function getCartSummary(params) {
  return request({
    url: '/api/customer/cart',
    data: params || {}
  })
}

export function addCartItem(productId, quantity, warehouseId) {
  return request({
    url: '/api/customer/cart',
    method: 'POST',
    data: {
      productId,
      quantity,
      warehouseId
    }
  })
}

export function updateCartItem(id, quantity, warehouseId) {
  return request({
    url: '/api/customer/cart/' + id,
    method: 'PUT',
    data: {
      quantity,
      warehouseId
    }
  })
}

export function removeCartItem(id) {
  return request({
    url: '/api/customer/cart/' + id,
    method: 'DELETE'
  })
}

export function clearCart() {
  return request({
    url: '/api/customer/cart',
    method: 'DELETE'
  })
}
