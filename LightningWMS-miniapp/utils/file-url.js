import { API_BASE_URL } from '@/config/index.js'

export function resolveFileUrl(url) {
  if (!url) {
    return ''
  }
  const value = String(url).trim()
  if (/^(https?:|data:|blob:)/i.test(value)) {
    return value
  }
  return API_BASE_URL.replace(/\/+$/, '') + '/' + value.replace(/^\/+/, '')
}
