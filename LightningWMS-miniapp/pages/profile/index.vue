<template>
  <view class="profile-page">
    <view v-if="logged" class="profile-card">
      <view class="avatar">
        <image v-if="profile.avatar" :src="profile.avatar" mode="aspectFill"></image>
        <text v-else>{{ avatarText }}</text>
      </view>
      <view class="profile-info">
        <text class="nickname">{{ profile.nickname || '微信用户' }}</text>
        <text class="phone">{{ profile.phone || '微信账号已登录' }}</text>
      </view>
    </view>

    <view v-else class="login-card">
      <text class="login-card__title">欢迎来到闪电仓</text>
      <text class="login-card__desc">登录后可查看订单、维护地址并继续购买。</text>
      <button class="primary-button" @tap="goLogin">微信登录</button>
    </view>

    <view v-if="logged" class="summary-card">
      <view class="summary-item" data-status="WAIT_PAY" @tap="goOrders">
        <text class="summary-item__num">{{ summary.waitPayCount || 0 }}</text>
        <text class="summary-item__label">待支付</text>
      </view>
      <view class="summary-item" data-status="PENDING" @tap="goOrders">
        <text class="summary-item__num">{{ summary.pendingCount || 0 }}</text>
        <text class="summary-item__label">已下单</text>
      </view>
      <view class="summary-item" data-status="PICKING" @tap="goOrders">
        <text class="summary-item__num">{{ summary.processingCount || 0 }}</text>
        <text class="summary-item__label">拣货中</text>
      </view>
      <view class="summary-item" data-status="WAIT_OUTBOUND" @tap="goOrders">
        <text class="summary-item__num">{{ summary.waitOutboundCount || 0 }}</text>
        <text class="summary-item__label">配送中</text>
      </view>
      <view class="summary-item" data-status="FINISHED" @tap="goOrders">
        <text class="summary-item__num">{{ summary.finishedCount || 0 }}</text>
        <text class="summary-item__label">已完成</text>
      </view>
    </view>

    <view class="menu-card">
      <view class="menu-row" data-url="/pages/order/list" @tap="goPage">
        <text class="menu-row__title">我的订单</text>
        <text class="menu-row__arrow">›</text>
      </view>
      <view class="menu-row" data-url="/pages/address/index" @tap="goPage">
        <text class="menu-row__title">收货地址</text>
        <text class="menu-row__arrow">›</text>
      </view>
      <view v-if="logged" class="menu-row" @tap="logout">
        <text class="menu-row__title menu-row__title--danger">退出登录</text>
        <text class="menu-row__arrow">›</text>
      </view>
    </view>
  </view>
</template>

<script>
import { getCurrentCustomer } from '@/api/auth.js'
import { getOrderSummary } from '@/api/order.js'
import {
  clearCustomerSession,
  getCustomerSession,
  hasCustomerSession,
  updateCustomerProfile
} from '@/utils/session.js'

export default {
  data() {
    return {
      logged: false,
      profile: {},
      summary: {}
    }
  },
  computed: {
    avatarText() {
      const name = this.profile && this.profile.nickname ? this.profile.nickname : '微'
      return String(name).slice(0, 1)
    }
  },
  onShow() {
    this.syncLocalSession()
    if (this.logged) {
      this.refreshProfile(false)
      this.loadSummary()
    }
  },
  methods: {
    syncLocalSession() {
      const session = getCustomerSession()
      this.logged = Boolean(session.token)
      this.profile = session.profile || {}
      if (!this.logged) {
        this.summary = {}
      }
    },
    refreshProfile(showToast) {
      if (!hasCustomerSession()) {
        this.goLogin()
        return
      }
      getCurrentCustomer().then((profile) => {
        this.profile = profile || {}
        updateCustomerProfile(this.profile)
        if (showToast !== false) {
          uni.showToast({
            title: '已刷新',
            icon: 'success'
          })
        }
      })
    },
    loadSummary() {
      getOrderSummary().then((data) => {
        this.summary = data || {}
      })
    },
    goLogin() {
      uni.navigateTo({
        url: '/pages/auth/login'
      })
    },
    goOrders(event) {
      if (!this.logged) {
        this.goLogin()
        return
      }
      const status = event.currentTarget.dataset.status || ''
      uni.navigateTo({
        url: '/pages/order/list?status=' + status
      })
    },
    goPage(event) {
      if (!this.logged) {
        this.goLogin()
        return
      }
      const url = event.currentTarget.dataset.url
      uni.navigateTo({
        url
      })
    },
    logout() {
      uni.showModal({
        title: '退出登录',
        content: '确定退出当前微信账号吗？',
        success: (result) => {
          if (!result.confirm) {
            return
          }
          clearCustomerSession()
          this.syncLocalSession()
          uni.showToast({
            title: '已退出',
            icon: 'none'
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  padding: 24rpx;
}

.profile-card {
  display: flex;
  align-items: center;
  padding: 34rpx;
  border-radius: 30rpx;
  color: #ffffff;
  background: linear-gradient(135deg, #0f4c81, #1f6feb);
  box-shadow: 0 18rpx 50rpx rgba(31, 111, 235, 0.22);
}

.avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  width: 116rpx;
  height: 116rpx;
  border: 4rpx solid rgba(255, 255, 255, 0.65);
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.18);
  font-size: 46rpx;
  font-weight: 900;
}

.avatar image {
  width: 100%;
  height: 100%;
}

.profile-info {
  display: flex;
  flex-direction: column;
  margin-left: 26rpx;
}

.nickname {
  font-size: 38rpx;
  font-weight: 900;
}

.phone {
  margin-top: 10rpx;
  font-size: 25rpx;
  opacity: 0.86;
}

.login-card {
  padding: 46rpx 34rpx;
  border-radius: 30rpx;
  background: #ffffff;
  box-shadow: 0 12rpx 34rpx rgba(31, 41, 51, 0.06);
}

.login-card__title {
  display: block;
  font-size: 38rpx;
  font-weight: 900;
  color: #1f2933;
}

.login-card__desc {
  display: block;
  margin: 12rpx 0 28rpx;
  color: #7b8794;
  font-size: 25rpx;
}

.primary-button {
  width: 240rpx;
  height: 72rpx;
  line-height: 72rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 27rpx;
  font-weight: 800;
}

.summary-card {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 10rpx;
  margin-top: 22rpx;
  padding: 24rpx 16rpx;
  border-radius: 26rpx;
  background: #ffffff;
  box-shadow: 0 12rpx 34rpx rgba(31, 41, 51, 0.06);
}

.summary-item {
  text-align: center;
}

.summary-item__num {
  display: block;
  color: #1f6feb;
  font-size: 34rpx;
  font-weight: 900;
}

.summary-item__label {
  display: block;
  margin-top: 8rpx;
  color: #7b8794;
  font-size: 23rpx;
}

.menu-card {
  overflow: hidden;
  margin-top: 22rpx;
  border-radius: 26rpx;
  background: #ffffff;
  box-shadow: 0 12rpx 34rpx rgba(31, 41, 51, 0.06);
}

.menu-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 98rpx;
  padding: 0 30rpx;
  border-bottom: 1rpx solid #edf1f7;
}

.menu-row:last-child {
  border-bottom: 0;
}

.menu-row__title {
  color: #1f2933;
  font-size: 29rpx;
  font-weight: 700;
}

.menu-row__title--danger {
  color: #e11d48;
}

.menu-row__arrow {
  color: #a0a9b4;
  font-size: 44rpx;
}
</style>
