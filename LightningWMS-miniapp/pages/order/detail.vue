<template>
  <view class="detail-page">
    <view v-if="order" class="status-card">
      <text class="status-card__text">{{ order.statusText }}</text>
      <text class="status-card__no">订单号：{{ order.orderNo }}</text>
      <text v-if="order.status === 'WAIT_PAY'" class="status-card__tip">
        请在 {{ formatCountdown(paymentRemainingSeconds) }} 内完成支付，超时将自动取消
      </text>
      <text v-if="order.status === 'WAIT_OUTBOUND'" class="status-card__tip">骑手配送中，约15分钟后自动完成</text>
    </view>

    <view v-if="order" class="section-card">
      <view class="info-row">
        <text class="info-row__label">收货人</text>
        <text class="info-row__value">{{ order.receiverName }} {{ order.receiverPhone }}</text>
      </view>
      <view class="info-row">
        <text class="info-row__label">配送地址</text>
        <text class="info-row__value">{{ order.deliveryAddress }}</text>
      </view>
      <view class="info-row">
        <text class="info-row__label">配送时段</text>
        <text class="info-row__value">{{ order.deliveryTimeSlot || '-' }}</text>
      </view>
      <view class="info-row">
        <text class="info-row__label">下单时间</text>
        <text class="info-row__value">{{ shortDateTime(order.createTime) }}</text>
      </view>
      <view class="info-row">
        <text class="info-row__label">拣货时间</text>
        <text class="info-row__value">{{ shortDateTime(order.pickTime) }}</text>
      </view>
      <view class="info-row">
        <text class="info-row__label">送达时间</text>
        <text class="info-row__value">{{ shortDateTime(order.deliveredTime) }}</text>
      </view>
      <view class="info-row" v-if="order.remark">
        <text class="info-row__label">备注</text>
        <text class="info-row__value">{{ order.remark }}</text>
      </view>
    </view>

    <view v-if="order" class="section-card">
      <view class="section-head">
        <text class="section-title">商品明细</text>
        <text class="section-sub">共 {{ qty(order.totalQty) }} 件</text>
      </view>
      <view v-for="item in itemList" :key="item.productId" class="goods-row">
        <view class="goods-row__cover">
          <image v-if="item.imageUrl" :src="resolveImageUrl(item.imageUrl)" mode="aspectFill"></image>
          <text v-else>{{ productInitial(item.productName) }}</text>
        </view>
        <view class="goods-row__body">
          <text class="goods-row__name">{{ item.productName }}</text>
          <text class="goods-row__meta">{{ productSpecText(item) }}</text>
          <view class="goods-row__bottom">
            <text>￥{{ money(item.unitPrice) }}</text>
            <text>x {{ qty(item.quantity) }}</text>
          </view>
        </view>
      </view>
      <view class="amount-row">
        <text>订单合计</text>
        <text class="amount-row__value">￥{{ money(order.totalAmount) }}</text>
      </view>
    </view>

    <view v-if="order && order.status === 'WAIT_PAY'" class="bottom-actions">
      <button class="action-button action-button--ghost" @tap="cancelWaitingOrder">取消订单</button>
      <button class="action-button action-button--primary" @tap="openPay">确认支付</button>
    </view>

    <mock-wechat-pay
      :visible="payVisible"
      :order-no="order ? order.orderNo : ''"
      :amount="order ? order.totalAmount : 0"
      :remaining-seconds="paymentRemainingSeconds"
      @success="handlePaySuccess"
      @cancel="handlePayCancel"
    />
  </view>
</template>

<script>
import { cancelOrder, getOrderDetail, payOrder } from '@/api/order.js'
import MockWechatPay from '@/components/MockWechatPay.vue'
import { money, productSpecText, qty, shortDateTime } from '@/utils/format.js'
import { resolveFileUrl } from '@/utils/file-url.js'

export default {
  components: {
    MockWechatPay
  },
  data() {
    return {
      id: '',
      order: null,
      paymentRemainingSeconds: 0,
      countdownTimer: null,
      payVisible: false
    }
  },
  computed: {
    itemList() {
      return this.order && this.order.itemList ? this.order.itemList : []
    }
  },
  onLoad(options) {
    this.id = options.id || ''
    this.loadDetail()
  },
  onUnload() {
    this.clearCountdown()
  },
  methods: {
    money,
    productSpecText,
    qty,
    shortDateTime,
    loadDetail() {
      if (!this.id) {
        return
      }
      getOrderDetail(this.id).then((data) => {
        this.order = data
        this.paymentRemainingSeconds = Number(data && data.paymentRemainingSeconds ? data.paymentRemainingSeconds : 0)
        this.startCountdown()
      })
    },
    startCountdown() {
      this.clearCountdown()
      if (!this.order || this.order.status !== 'WAIT_PAY') {
        return
      }
      this.countdownTimer = setInterval(() => {
        if (this.paymentRemainingSeconds <= 0) {
          this.clearCountdown()
          this.loadDetail()
          return
        }
        this.paymentRemainingSeconds -= 1
      }, 1000)
    },
    clearCountdown() {
      if (this.countdownTimer) {
        clearInterval(this.countdownTimer)
        this.countdownTimer = null
      }
    },
    formatCountdown(seconds) {
      const totalSeconds = Math.max(Number(seconds || 0), 0)
      const minutes = Math.floor(totalSeconds / 60)
      const restSeconds = totalSeconds % 60
      return String(minutes).padStart(2, '0') + ':' + String(restSeconds).padStart(2, '0')
    },
    cancelWaitingOrder() {
      if (!this.order || this.order.status !== 'WAIT_PAY') {
        return
      }
      uni.showModal({
        title: '取消订单',
        content: '确定取消该待支付订单吗？',
        confirmText: '确认取消',
        success: (result) => {
          if (!result.confirm) {
            return
          }
          cancelOrder(this.order.id).then(() => {
            uni.showToast({
              title: '订单已取消',
              icon: 'success'
            })
            this.loadDetail()
          })
        }
      })
    },
    openPay() {
      if (!this.order || this.order.status !== 'WAIT_PAY') {
        return
      }
      if (this.paymentRemainingSeconds <= 0) {
        uni.showToast({
          title: '订单已超时，请刷新后查看',
          icon: 'none'
        })
        this.loadDetail()
        return
      }
      this.payVisible = true
    },
    handlePayCancel() {
      this.payVisible = false
      uni.showToast({
        title: '订单仍待支付',
        icon: 'none'
      })
    },
    handlePaySuccess() {
      if (!this.order) {
        return
      }
      payOrder(this.order.id).then(() => {
        this.payVisible = false
        uni.showToast({
          title: '支付成功',
          icon: 'success'
        })
        this.loadDetail()
      })
    },
    productInitial(name) {
      return name ? String(name).slice(0, 1) : '货'
    },
    resolveImageUrl(url) {
      return resolveFileUrl(url)
    }
  }
}
</script>

<style scoped>
.detail-page {
  min-height: 100vh;
  padding: 24rpx 24rpx 150rpx;
}

.status-card {
  padding: 34rpx;
  border-radius: 30rpx;
  color: #ffffff;
  background: linear-gradient(135deg, #0f4c81, #1f6feb);
  box-shadow: 0 18rpx 50rpx rgba(31, 111, 235, 0.22);
}

.status-card__text {
  display: block;
  font-size: 40rpx;
  font-weight: 900;
}

.status-card__no {
  display: block;
  margin-top: 12rpx;
  font-size: 25rpx;
  opacity: 0.88;
}

.status-card__tip {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  opacity: 0.9;
}

.section-card {
  margin-top: 20rpx;
  padding: 26rpx;
  border-radius: 28rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.section-head,
.info-row,
.goods-row__bottom,
.amount-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.section-title {
  color: #1f2933;
  font-size: 31rpx;
  font-weight: 900;
}

.section-sub {
  color: #7b8794;
  font-size: 24rpx;
}

.info-row {
  align-items: flex-start;
  min-height: 76rpx;
  padding: 18rpx 0;
  border-bottom: 1rpx solid #edf1f7;
}

.info-row:last-child {
  border-bottom: 0;
}

.info-row__label {
  width: 150rpx;
  color: #7b8794;
  font-size: 25rpx;
}

.info-row__value {
  flex: 1;
  color: #1f2933;
  text-align: right;
  font-size: 25rpx;
  line-height: 1.45;
}

.goods-row {
  display: flex;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #edf1f7;
}

.goods-row__cover {
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  width: 104rpx;
  height: 104rpx;
  border-radius: 18rpx;
  color: #1f6feb;
  background: #eef5ff;
  font-size: 38rpx;
  font-weight: 900;
}

.goods-row__cover image {
  width: 100%;
  height: 100%;
}

.goods-row__body {
  flex: 1;
  margin-left: 18rpx;
}

.goods-row__name {
  display: block;
  color: #1f2933;
  font-size: 28rpx;
  font-weight: 800;
}

.goods-row__meta {
  display: block;
  margin-top: 8rpx;
  color: #7b8794;
  font-size: 23rpx;
}

.goods-row__bottom {
  margin-top: 14rpx;
  color: #52616f;
  font-size: 25rpx;
}

.amount-row {
  padding-top: 24rpx;
  color: #1f2933;
  font-size: 28rpx;
  font-weight: 800;
}

.amount-row__value {
  color: #f97316;
  font-size: 36rpx;
  font-weight: 900;
}

.bottom-actions {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  display: flex;
  gap: 18rpx;
  padding: 18rpx 24rpx calc(18rpx + env(safe-area-inset-bottom));
  background: #ffffff;
  box-shadow: 0 -12rpx 30rpx rgba(31, 41, 51, 0.08);
}

.action-button {
  flex: 1;
  height: 78rpx;
  line-height: 78rpx;
  border-radius: 999rpx;
  font-size: 28rpx;
  font-weight: 900;
}

.action-button--ghost {
  color: #52616f;
  background: #eef2f7;
}

.action-button--primary {
  color: #ffffff;
  background: #1f6feb;
}
</style>
