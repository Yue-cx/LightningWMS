<template>
  <view class="order-page">
    <scroll-view scroll-x class="status-bar">
      <view
        v-for="item in tabs"
        :key="item.value"
        class="status-chip"
        :class="currentStatus === item.value ? 'status-chip--active' : ''"
        :data-status="item.value"
        @tap="changeStatus"
      >{{ item.label }}</view>
    </scroll-view>

    <view v-if="orders.length === 0 && !loading" class="empty-card">
      <text class="empty-card__title">暂无订单</text>
      <text class="empty-card__desc">下单后可在这里查看进度。</text>
      <button class="primary-button" @tap="goProduct">去选购</button>
    </view>

    <view class="order-list">
      <view v-for="item in orders" :key="item.id" class="order-card" :data-id="item.id" @tap="goDetail">
        <view class="order-card__head">
          <text class="order-card__no">{{ item.orderNo }}</text>
          <text class="order-card__status">{{ item.statusText }}</text>
        </view>
        <text class="order-card__summary">{{ item.itemSummary || '商品明细' }}</text>
        <view class="order-card__meta">
          <text>{{ item.deliveryTimeSlot || '未设置配送时段' }}</text>
          <text>{{ shortDateTime(item.createTime) }}</text>
        </view>
        <text v-if="item.status === 'WAIT_PAY'" class="order-card__countdown">
          剩余支付时间 {{ formatCountdown(item.paymentRemainingSeconds) }}
        </text>
        <view class="order-card__foot">
          <text>共 {{ qty(item.totalQty) }} 件</text>
          <text class="order-card__amount">￥{{ money(item.totalAmount) }}</text>
        </view>
      </view>
    </view>

    <view v-if="loading" class="load-tip">加载中...</view>
    <view v-if="!hasMore && orders.length > 0" class="load-tip">已经到底了</view>
  </view>
</template>

<script>
import { pageOrders } from '@/api/order.js'
import { money, qty, shortDateTime } from '@/utils/format.js'
import { hasCustomerSession } from '@/utils/session.js'

export default {
  data() {
    return {
      tabs: [
        { label: '全部', value: '' },
        { label: '待支付', value: 'WAIT_PAY' },
        { label: '已下单', value: 'PENDING' },
        { label: '拣货中', value: 'PICKING' },
        { label: '配送中', value: 'WAIT_OUTBOUND' },
        { label: '已完成', value: 'FINISHED' },
        { label: '已取消', value: 'CANCELLED' }
      ],
      currentStatus: '',
      orders: [],
      current: 1,
      size: 10,
      total: 0,
      loading: false
    }
  },
  computed: {
    hasMore() {
      return this.orders.length < this.total
    }
  },
  onLoad(options) {
    this.currentStatus = options.status || ''
  },
  onShow() {
    if (!hasCustomerSession()) {
      uni.navigateTo({
        url: '/pages/auth/login'
      })
      return
    }
    this.reloadOrders()
  },
  onPullDownRefresh() {
    this.reloadOrders().finally(() => {
      uni.stopPullDownRefresh()
    })
  },
  onReachBottom() {
    if (!this.loading && this.hasMore) {
      this.current += 1
      this.loadOrders()
    }
  },
  methods: {
    money,
    qty,
    shortDateTime,
    formatCountdown(seconds) {
      const totalSeconds = Math.max(Number(seconds || 0), 0)
      const minutes = Math.floor(totalSeconds / 60)
      const restSeconds = totalSeconds % 60
      return String(minutes).padStart(2, '0') + ':' + String(restSeconds).padStart(2, '0')
    },
    reloadOrders() {
      this.current = 1
      this.orders = []
      this.total = 0
      return this.loadOrders()
    },
    loadOrders() {
      this.loading = true
      return pageOrders({
        current: this.current,
        size: this.size,
        status: this.currentStatus
      }).then((data) => {
        const records = data && data.records ? data.records : []
        this.total = data && data.total ? Number(data.total) : records.length
        if (this.current === 1) {
          this.orders = records
        } else {
          this.orders = this.orders.concat(records)
        }
      }).finally(() => {
        this.loading = false
      })
    },
    changeStatus(event) {
      this.currentStatus = event.currentTarget.dataset.status || ''
      this.reloadOrders()
    },
    goDetail(event) {
      const id = event.currentTarget.dataset.id
      uni.navigateTo({
        url: '/pages/order/detail?id=' + id
      })
    },
    goProduct() {
      uni.switchTab({
        url: '/pages/product/index'
      })
    }
  }
}
</script>

<style scoped>
.order-page {
  min-height: 100vh;
  padding: 24rpx;
}

.status-bar {
  width: 100%;
  white-space: nowrap;
}

.status-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 64rpx;
  margin-right: 14rpx;
  padding: 0 24rpx;
  border-radius: 999rpx;
  color: #52616f;
  background: #ffffff;
  font-size: 25rpx;
}

.status-chip--active {
  color: #ffffff;
  background: #1f6feb;
  font-weight: 800;
}

.order-list {
  margin-top: 24rpx;
}

.order-card {
  margin-bottom: 18rpx;
  padding: 26rpx;
  border-radius: 26rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.order-card__head,
.order-card__meta,
.order-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.order-card__no {
  color: #1f2933;
  font-size: 28rpx;
  font-weight: 900;
}

.order-card__status {
  color: #1f6feb;
  font-size: 24rpx;
  font-weight: 800;
}

.order-card__summary {
  display: block;
  margin-top: 18rpx;
  color: #1f2933;
  font-size: 28rpx;
  font-weight: 700;
}

.order-card__meta {
  margin-top: 14rpx;
  color: #7b8794;
  font-size: 23rpx;
}

.order-card__countdown {
  display: block;
  margin-top: 14rpx;
  color: #e11d48;
  font-size: 24rpx;
  font-weight: 800;
}

.order-card__foot {
  margin-top: 18rpx;
  padding-top: 18rpx;
  border-top: 1rpx solid #edf1f7;
  color: #52616f;
  font-size: 24rpx;
}

.order-card__amount {
  color: #f97316;
  font-size: 31rpx;
  font-weight: 900;
}

.empty-card {
  margin-top: 60rpx;
  padding: 70rpx 28rpx;
  border-radius: 28rpx;
  text-align: center;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.empty-card__title {
  display: block;
  color: #1f2933;
  font-size: 32rpx;
  font-weight: 900;
}

.empty-card__desc {
  display: block;
  margin: 12rpx 0 30rpx;
  color: #7b8794;
  font-size: 25rpx;
}

.primary-button {
  width: 220rpx;
  height: 72rpx;
  line-height: 72rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 27rpx;
  font-weight: 800;
}

.load-tip {
  padding: 26rpx 0;
  text-align: center;
  color: #98a2ad;
  font-size: 24rpx;
}
</style>
