const SELECTED_WAREHOUSE_KEY = 'LIGHTNING_SELECTED_WAREHOUSE'

function numberOrNull(value) {
  const numberValue = Number(value)
  return Number.isFinite(numberValue) ? numberValue : null
}

export function normalizeWarehouse(raw) {
  if (!raw || !raw.id) {
    return null
  }
  const longitude = raw.longitude !== undefined ? raw.longitude : raw.lng
  const latitude = raw.latitude !== undefined ? raw.latitude : raw.lat
  return {
    id: Number(raw.id),
    warehouseCode: raw.warehouseCode || '',
    warehouseName: raw.warehouseName || '',
    address: raw.address || '',
    contactPhone: raw.contactPhone || '',
    longitude: numberOrNull(longitude),
    latitude: numberOrNull(latitude),
    distance: typeof raw.distance === 'number' ? raw.distance : null,
    distanceText: raw.distanceText || ''
  }
}

export function getSelectedWarehouse() {
  const value = uni.getStorageSync(SELECTED_WAREHOUSE_KEY)
  if (!value) {
    return null
  }
  if (typeof value === 'string') {
    try {
      return normalizeWarehouse(JSON.parse(value))
    } catch (error) {
      return null
    }
  }
  return normalizeWarehouse(value)
}

export function setSelectedWarehouse(warehouse) {
  const normalized = normalizeWarehouse(warehouse)
  if (!normalized) {
    return null
  }
  uni.setStorageSync(SELECTED_WAREHOUSE_KEY, normalized)
  return normalized
}

export function calcDistanceMeters(from, to) {
  if (!from || !to) {
    return null
  }
  const fromLat = numberOrNull(from.latitude)
  const fromLng = numberOrNull(from.longitude)
  const toLat = numberOrNull(to.latitude)
  const toLng = numberOrNull(to.longitude)
  if (fromLat === null || fromLng === null || toLat === null || toLng === null) {
    return null
  }
  const radius = 6371000
  const rad = Math.PI / 180
  const dLat = (toLat - fromLat) * rad
  const dLng = (toLng - fromLng) * rad
  const a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
    + Math.cos(fromLat * rad) * Math.cos(toLat * rad)
    * Math.sin(dLng / 2) * Math.sin(dLng / 2)
  return radius * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
}

export function formatDistance(distance) {
  if (distance === null || distance === undefined || Number.isNaN(Number(distance))) {
    return '距离未知'
  }
  const meters = Number(distance)
  if (meters < 1000) {
    return Math.max(1, Math.round(meters)) + 'm'
  }
  return (meters / 1000).toFixed(1) + 'km'
}

