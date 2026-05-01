import { request } from '@/utils/request.js'

export function listAddresses() {
  return request({
    url: '/api/customer/addresses'
  })
}

export function getAddressDetail(id) {
  return request({
    url: '/api/customer/addresses/' + id
  })
}

export function saveAddress(data) {
  return request({
    url: '/api/customer/addresses',
    method: 'POST',
    data
  })
}

export function updateAddress(id, data) {
  return request({
    url: '/api/customer/addresses/' + id,
    method: 'PUT',
    data
  })
}

export function setDefaultAddress(id) {
  return request({
    url: '/api/customer/addresses/' + id + '/default',
    method: 'PUT'
  })
}

export function deleteAddress(id) {
  return request({
    url: '/api/customer/addresses/' + id,
    method: 'DELETE'
  })
}
