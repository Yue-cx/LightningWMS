import { request } from '@/utils/request.js'

export function listCategories() {
  return request({
    url: '/api/customer/categories'
  })
}

export function pageProducts(params) {
  return request({
    url: '/api/customer/products',
    data: params || {}
  })
}

export function getProductDetail(id, params) {
  return request({
    url: '/api/customer/products/' + id,
    data: params || {}
  })
}
