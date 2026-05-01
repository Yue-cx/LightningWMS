import { request } from '@/utils/request.js'

export function listWarehouses() {
  return request({
    url: '/api/customer/warehouses'
  })
}
