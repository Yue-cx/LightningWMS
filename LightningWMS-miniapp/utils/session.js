const TOKEN_KEY = 'LIGHTNING_CUSTOMER_TOKEN'
const PROFILE_KEY = 'LIGHTNING_CUSTOMER_PROFILE'

function safeProfile(raw) {
  if (!raw) {
    return null
  }
  if (typeof raw === 'object') {
    return raw
  }
  try {
    return JSON.parse(raw)
  } catch (error) {
    return null
  }
}

export function getCustomerToken() {
  return uni.getStorageSync(TOKEN_KEY) || ''
}

export function getCustomerProfile() {
  return safeProfile(uni.getStorageSync(PROFILE_KEY))
}

export function getCustomerSession() {
  return {
    token: getCustomerToken(),
    profile: getCustomerProfile()
  }
}

export function hasCustomerSession() {
  return Boolean(getCustomerToken())
}

export function saveCustomerSession(payload) {
  const token = payload && payload.token ? payload.token : ''
  const profile = payload && payload.userInfo ? payload.userInfo : null

  if (token) {
    uni.setStorageSync(TOKEN_KEY, token)
  }
  if (profile) {
    uni.setStorageSync(PROFILE_KEY, profile)
  }

  uni.$emit('customer-session-changed', {
    token,
    profile
  })
}

export function updateCustomerProfile(profile) {
  if (profile) {
    uni.setStorageSync(PROFILE_KEY, profile)
  }
  uni.$emit('customer-session-changed', {
    token: getCustomerToken(),
    profile
  })
}

export function clearCustomerSession() {
  uni.removeStorageSync(TOKEN_KEY)
  uni.removeStorageSync(PROFILE_KEY)
  uni.$emit('customer-session-changed', {
    token: '',
    profile: null
  })
}

