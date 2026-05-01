<template>
  <view v-if="visible" class="pay-mask">
    <view class="pay-panel">
      <view class="pay-grip"></view>
      <view class="pay-head">
        <view class="wechat-mark">¥</view>
        <view>
          <text class="pay-title">微信支付</text>
          <text class="pay-subtitle">闪电到家订单支付</text>
        </view>
      </view>

      <view class="pay-amount">￥{{ money(amount) }}</view>
      <text class="pay-order">订单号：{{ orderNo || '-' }}</text>
      <text v-if="remainingSeconds > 0" class="pay-countdown">
        请在 {{ formatCountdown(remainingSeconds) }} 内完成支付
      </text>
      <text v-else class="pay-countdown pay-countdown--danger">支付倒计时已结束</text>

      <view class="pay-method">
        <view class="pay-method__icon">微</view>
        <view class="pay-method__body">
          <text class="pay-method__title">零钱</text>
          <text class="pay-method__desc">模拟微信支付，不产生真实扣款</text>
        </view>
        <text class="pay-method__check">已选</text>
      </view>

      <view class="pay-actions">
        <button class="pay-button pay-button--ghost" :disabled="paying" @tap="cancelPay">取消支付</button>
        <button class="pay-button pay-button--primary" :loading="paying" :disabled="remainingSeconds <= 0" @tap="confirmPay">
          确认支付
        </button>
      </view>
    </view>
  </view>
</template>

<script>
import { money } from '@/utils/format.js'

export default {
  name: 'MockWechatPay',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    orderNo: {
      type: String,
      default: ''
    },
    amount: {
      type: [Number, String],
      default: 0
    },
    remainingSeconds: {
      type: Number,
      default: 0
    }
  },
  data() {
    return {
      paying: false
    }
  },
  methods: {
    money,
    formatCountdown(seconds) {
      const totalSeconds = Math.max(Number(seconds || 0), 0)
      const minutes = Math.floor(totalSeconds / 60)
      const restSeconds = totalSeconds % 60
      return String(minutes).padStart(2, '0') + ':' + String(restSeconds).padStart(2, '0')
    },
    cancelPay() {
      if (this.paying) {
        return
      }
      this.$emit('cancel')
    },
    confirmPay() {
      if (this.paying || this.remainingSeconds <= 0) {
        return
      }
      this.paying = true
      setTimeout(() => {
        this.paying = false
        this.$emit('success')
      }, 700)
    }
  }
}
</script>

<style scoped>
.pay-mask {
  position: fixed;
  z-index: 999;
  right: 0;
  bottom: 0;
  left: 0;
  top: 0;
  display: flex;
  align-items: flex-end;
  background: rgba(15, 23, 42, 0.45);
}

.pay-panel {
  width: 100%;
  padding: 18rpx 34rpx calc(34rpx + env(safe-area-inset-bottom));
  border-radius: 34rpx 34rpx 0 0;
  background: #ffffff;
  box-shadow: 0 -18rpx 46rpx rgba(15, 23, 42, 0.16);
}

.pay-grip {
  width: 78rpx;
  height: 8rpx;
  margin: 0 auto 28rpx;
  border-radius: 999rpx;
  background: #dbe4f0;
}

.pay-head {
  display: flex;
  align-items: center;
}

.wechat-mark {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 70rpx;
  height: 70rpx;
  margin-right: 18rpx;
  border-radius: 22rpx;
  color: #ffffff;
  background: #19be6b;
  font-size: 36rpx;
  font-weight: 900;
}

.pay-title {
  display: block;
  color: #1f2933;
  font-size: 34rpx;
  font-weight: 900;
}

.pay-subtitle {
  display: block;
  margin-top: 6rpx;
  color: #7b8794;
  font-size: 24rpx;
}

.pay-amount {
  margin-top: 38rpx;
  color: #111827;
  text-align: center;
  font-size: 66rpx;
  font-weight: 900;
}

.pay-order,
.pay-countdown {
  display: block;
  margin-top: 12rpx;
  color: #7b8794;
  text-align: center;
  font-size: 24rpx;
}

.pay-countdown {
  color: #1f6feb;
  font-weight: 800;
}

.pay-countdown--danger {
  color: #e11d48;
}

.pay-method {
  display: flex;
  align-items: center;
  margin-top: 34rpx;
  padding: 24rpx;
  border-radius: 24rpx;
  background: #f5f7fb;
}

.pay-method__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 58rpx;
  height: 58rpx;
  border-radius: 18rpx;
  color: #ffffff;
  background: #19be6b;
  font-size: 26rpx;
  font-weight: 900;
}

.pay-method__body {
  flex: 1;
  margin-left: 18rpx;
}

.pay-method__title {
  display: block;
  color: #1f2933;
  font-size: 28rpx;
  font-weight: 800;
}

.pay-method__desc {
  display: block;
  margin-top: 6rpx;
  color: #7b8794;
  font-size: 22rpx;
}

.pay-method__check {
  color: #19be6b;
  font-size: 34rpx;
  font-weight: 900;
}

.pay-actions {
  display: flex;
  gap: 18rpx;
  margin-top: 34rpx;
}

.pay-button {
  flex: 1;
  height: 82rpx;
  line-height: 82rpx;
  border-radius: 999rpx;
  font-size: 28rpx;
  font-weight: 900;
}

.pay-button--ghost {
  color: #52616f;
  background: #eef2f7;
}

.pay-button--primary {
  color: #ffffff;
  background: #19be6b;
}
</style>
