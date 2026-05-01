<template>
  <view class="checkout-page">
    <view class="section-card">
      <view class="section-head">
        <text class="section-title">收货地址</text>
        <text class="section-action" @tap="addAddress">新增地址</text>
      </view>

      <view v-if="addressList.length === 0" class="address-empty" @tap="addAddress">
        <text class="address-empty__title">还没有收货地址</text>
        <text class="address-empty__desc">点击新增一个配送地址</text>
      </view>

      <view
        v-for="item in addressList"
        :key="item.id"
        class="address-card"
        :class="selectedAddressId === item.id ? 'address-card--active' : ''"
        :data-id="item.id"
        @tap="selectAddress"
      >
        <view class="address-card__top">
          <text class="address-card__name">{{ item.receiverName }}</text>
          <text class="address-card__phone">{{ item.receiverPhone }}</text>
          <text v-if="item.defaultAddress" class="default-tag">默认</text>
        </view>
        <text class="address-card__text">{{ item.address }}</text>
      </view>
    </view>

    <view class="section-card">
      <view class="section-head">
        <text class="section-title">配送信息</text>
      </view>
      <view class="info-row">
        <text class="info-row__label">发货仓库</text>
        <text class="info-row__value">{{ checkout.warehouseName || '-' }}</text>
      </view>
      <picker :range="slotLabels" :value="selectedSlotIndex" @change="changeSlot">
        <view class="info-row info-row--picker">
          <text class="info-row__label">配送时段</text>
          <text class="info-row__value">{{ selectedSlotLabel || '请选择配送时段' }}</text>
        </view>
      </picker>
      <textarea
        class="remark"
        v-model="remark"
        maxlength="255"
        placeholder="订单备注，选填"
      />
    </view>

    <view class="section-card">
      <view class="section-head">
        <text class="section-title">商品明细</text>
        <text class="section-sub">共 {{ qty(cart.totalQty) }} 件</text>
      </view>
      <view v-for="item in cartItems" :key="item.id" class="goods-row">
        <view class="goods-row__cover">
          <image v-if="item.imageUrl" :src="resolveImageUrl(item.imageUrl)" mode="aspectFill"></image>
          <text v-else>{{ productInitial(item.productName) }}</text>
        </view>
        <view class="goods-row__body">
          <text class="goods-row__name">{{ item.productName }}</text>
          <text class="goods-row__meta">{{ productSpecText(item) }}</text>
          <view class="goods-row__bottom">
            <text>￥{{ money(item.salePrice) }}</text>
            <text>x {{ qty(item.quantity) }}</text>
          </view>
        </view>
      </view>
    </view>

    <view class="bottom-bar">
      <view class="amount">
        <text class="amount__label">合计</text>
        <text class="amount__value">￥{{ money(cart.totalAmount) }}</text>
      </view>
      <button class="submit-button" :loading="submitting" @tap="submit">提交订单</button>
    </view>

    <mock-wechat-pay
      :visible="payVisible"
      :order-no="pendingPayOrder.orderNo"
      :amount="pendingPayOrder.totalAmount"
      :remaining-seconds="payRemainingSeconds"
      @success="handlePaySuccess"
      @cancel="handlePayCancel"
    />
  </view>
</template>

<script>
import { getCheckoutInfo, payOrder, submitOrder } from '@/api/order.js'
import MockWechatPay from '@/components/MockWechatPay.vue'
import { money, productSpecText, qty } from '@/utils/format.js'
import { resolveFileUrl } from '@/utils/file-url.js'
import { hasCustomerSession } from '@/utils/session.js'
import { getSelectedWarehouse } from '@/utils/warehouse.js'

export default {
  components: {
    MockWechatPay
  },
  data() {
    return {
      checkout: {},
      cart: {},
      addressList: [],
      deliveryTimeSlots: [],
      selectedAddressId: '',
      selectedSlotIndex: 0,
      remark: '',
      submitting: false,
      selectedWarehouse: null,
      payVisible: false,
      pendingPayOrder: {},
      payRemainingSeconds: 0,
      payTimer: null
    }
  },
  computed: {
    selectedWarehouseId() {
      return this.selectedWarehouse && this.selectedWarehouse.id ? Number(this.selectedWarehouse.id) : ''
    },
    cartItems() {
      return this.cart && this.cart.items ? this.cart.items : []
    },
    slotLabels() {
      return this.deliveryTimeSlots.map((item) => item.label || item.value)
    },
    selectedSlot() {
      return this.deliveryTimeSlots[this.selectedSlotIndex] || null
    },
    selectedSlotLabel() {
      return this.selectedSlot ? (this.selectedSlot.label || this.selectedSlot.value) : ''
    }
  },
  onShow() {
    if (!hasCustomerSession()) {
      uni.navigateTo({
        url: '/pages/auth/login'
      })
      return
    }
    this.selectedWarehouse = getSelectedWarehouse()
    if (!this.selectedWarehouseId) {
      uni.navigateTo({
        url: '/pages/warehouse/select'
      })
      return
    }
    this.loadCheckout()
  },
  onUnload() {
    this.clearPayTimer()
  },
  methods: {
    money,
    productSpecText,
    qty,
    loadCheckout() {
      getCheckoutInfo({
        warehouseId: this.selectedWarehouseId
      }).then((data) => {
        this.checkout = data || {}
        this.cart = this.checkout.cart || {}
        this.addressList = this.checkout.addressList || []
        this.deliveryTimeSlots = this.checkout.deliveryTimeSlots || []
        const defaultAddress = this.addressList.find((item) => item.defaultAddress) || this.addressList[0]
        this.selectedAddressId = defaultAddress ? defaultAddress.id : ''
        this.selectedSlotIndex = this.resolveDefaultSlotIndex(this.checkout.defaultDeliveryTimeSlot)
      })
    },
    resolveDefaultSlotIndex(value) {
      if (!value) {
        return 0
      }
      const index = this.deliveryTimeSlots.findIndex((item) => item.value === value)
      return index >= 0 ? index : 0
    },
    productInitial(name) {
      return name ? String(name).slice(0, 1) : '货'
    },
    resolveImageUrl(url) {
      return resolveFileUrl(url)
    },
    selectAddress(event) {
      this.selectedAddressId = Number(event.currentTarget.dataset.id)
    },
    changeSlot(event) {
      this.selectedSlotIndex = Number(event.detail.value || 0)
    },
    addAddress() {
      uni.navigateTo({
        url: '/pages/address/edit'
      })
    },
    submit() {
      if (this.submitting) {
        return
      }
      if (!this.selectedAddressId) {
        uni.showToast({
          title: '请先选择收货地址',
          icon: 'none'
        })
        return
      }
      if (!this.selectedSlot) {
        uni.showToast({
          title: '请选择配送时段',
          icon: 'none'
        })
        return
      }
      this.submitting = true
      submitOrder({
        addressId: this.selectedAddressId,
        warehouseId: this.selectedWarehouseId,
        deliveryTimeSlot: this.selectedSlot.value,
        remark: this.remark
      }).then((data) => {
        this.pendingPayOrder = {
          orderId: data && data.orderId ? data.orderId : '',
          orderNo: data && data.orderNo ? data.orderNo : '',
          totalAmount: this.cart.totalAmount || 0
        }
        this.payRemainingSeconds = Number(data && data.paymentRemainingSeconds ? data.paymentRemainingSeconds : 600)
        this.payVisible = true
        this.startPayTimer()
      }).finally(() => {
        this.submitting = false
      })
    },
    startPayTimer() {
      this.clearPayTimer()
      this.payTimer = setInterval(() => {
        if (this.payRemainingSeconds <= 0) {
          this.clearPayTimer()
          return
        }
        this.payRemainingSeconds -= 1
      }, 1000)
    },
    clearPayTimer() {
      if (this.payTimer) {
        clearInterval(this.payTimer)
        this.payTimer = null
      }
    },
    handlePaySuccess() {
      if (!this.pendingPayOrder.orderId) {
        return
      }
      payOrder(this.pendingPayOrder.orderId).then(() => {
        this.clearPayTimer()
        this.payVisible = false
        uni.showToast({
          title: '支付成功',
          icon: 'success'
        })
        setTimeout(() => {
          uni.redirectTo({
            url: '/pages/order/detail?id=' + this.pendingPayOrder.orderId
          })
        }, 350)
      })
    },
    handlePayCancel() {
      this.clearPayTimer()
      this.payVisible = false
      const orderId = this.pendingPayOrder.orderId
      uni.showToast({
        title: '订单待支付',
        icon: 'none'
      })
      setTimeout(() => {
        uni.redirectTo({
          url: '/pages/order/detail?id=' + orderId
        })
      }, 350)
    }
  }
}
</script>

<style scoped>
.checkout-page {
  min-height: 100vh;
  padding: 24rpx 24rpx 150rpx;
}

.section-card {
  margin-bottom: 20rpx;
  padding: 26rpx;
  border-radius: 28rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18rpx;
}

.section-title {
  font-size: 31rpx;
  font-weight: 900;
  color: #1f2933;
}

.section-action,
.section-sub {
  color: #1f6feb;
  font-size: 24rpx;
}

.address-empty {
  padding: 36rpx 24rpx;
  border: 2rpx dashed #dbe4f0;
  border-radius: 22rpx;
  text-align: center;
}

.address-empty__title {
  display: block;
  color: #1f2933;
  font-size: 28rpx;
  font-weight: 800;
}

.address-empty__desc {
  display: block;
  margin-top: 8rpx;
  color: #7b8794;
  font-size: 24rpx;
}

.address-card {
  margin-bottom: 16rpx;
  padding: 22rpx;
  border: 2rpx solid #edf1f7;
  border-radius: 22rpx;
  background: #ffffff;
}

.address-card--active {
  border-color: #1f6feb;
  background: #f3f8ff;
}

.address-card__top {
  display: flex;
  align-items: center;
}

.address-card__name {
  color: #1f2933;
  font-size: 29rpx;
  font-weight: 800;
}

.address-card__phone {
  margin-left: 18rpx;
  color: #52616f;
  font-size: 25rpx;
}

.default-tag {
  margin-left: 14rpx;
  padding: 4rpx 12rpx;
  border-radius: 999rpx;
  color: #1f6feb;
  background: #e9f2ff;
  font-size: 21rpx;
}

.address-card__text {
  display: block;
  margin-top: 12rpx;
  color: #52616f;
  font-size: 25rpx;
  line-height: 1.45;
}

.info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 82rpx;
  border-bottom: 1rpx solid #edf1f7;
}

.info-row--picker .info-row__value {
  color: #1f6feb;
}

.info-row__label {
  color: #7b8794;
  font-size: 26rpx;
}

.info-row__value {
  color: #1f2933;
  font-size: 26rpx;
}

.remark {
  width: 100%;
  min-height: 130rpx;
  margin-top: 22rpx;
  padding: 22rpx;
  border-radius: 20rpx;
  background: #f5f7fb;
  color: #1f2933;
  font-size: 26rpx;
}

.goods-row {
  display: flex;
  padding: 18rpx 0;
  border-bottom: 1rpx solid #edf1f7;
}

.goods-row:last-child {
  border-bottom: 0;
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
  display: flex;
  justify-content: space-between;
  margin-top: 14rpx;
  color: #52616f;
  font-size: 25rpx;
}

.bottom-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  display: flex;
  align-items: center;
  padding: 18rpx 24rpx calc(18rpx + env(safe-area-inset-bottom));
  background: #ffffff;
  box-shadow: 0 -12rpx 30rpx rgba(31, 41, 51, 0.08);
}

.amount {
  flex: 1;
}

.amount__label {
  color: #7b8794;
  font-size: 24rpx;
}

.amount__value {
  margin-left: 8rpx;
  color: #f97316;
  font-size: 38rpx;
  font-weight: 900;
}

.submit-button {
  width: 240rpx;
  height: 76rpx;
  line-height: 76rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 28rpx;
  font-weight: 800;
}
</style>
