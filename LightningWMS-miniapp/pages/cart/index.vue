<template>
  <view class="cart-page">
    <view v-if="!logged" class="state-card">
      <text class="state-card__icon">仓</text>
      <text class="state-card__title">登录后查看购物车</text>
      <text class="state-card__desc">使用微信登录后，可以同步购物车和订单。</text>
      <button class="primary-button" @tap="goLogin">微信登录</button>
    </view>

    <view v-else-if="items.length === 0 && !loading" class="state-card">
      <text class="state-card__icon">空</text>
      <text class="state-card__title">购物车还是空的</text>
      <text class="state-card__desc">去挑选一些需要的商品吧。</text>
      <button class="primary-button" @tap="goProduct">去选购</button>
    </view>

    <view v-else class="cart-list">
      <view class="cart-list__head">
        <text class="cart-list__title">购物车</text>
        <text class="cart-list__clear" @tap="handleClearCart">清空购物车</text>
      </view>
      <view v-for="item in items" :key="item.id" class="cart-item">
        <view class="cart-item__cover">
          <image v-if="item.imageUrl" :src="resolveImageUrl(item.imageUrl)" mode="aspectFill"></image>
          <text v-else>{{ productInitial(item.productName) }}</text>
        </view>
        <view class="cart-item__body">
          <view class="cart-item__top">
            <text class="cart-item__name">{{ item.productName }}</text>
            <text class="cart-item__remove" :data-id="item.id" @tap="removeItem">删除</text>
          </view>
          <text class="cart-item__meta">{{ productSpecText(item) }}</text>
          <view class="cart-item__bottom">
            <text class="cart-item__price">￥{{ money(item.salePrice) }}</text>
            <view class="stepper">
              <button class="stepper__button" :data-id="item.id" data-type="minus" @tap="changeQty">-</button>
              <text class="stepper__value">{{ qty(item.quantity) }}</text>
              <button class="stepper__button" :data-id="item.id" data-type="plus" @tap="changeQty">+</button>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view v-if="logged && items.length > 0" class="settle-bar">
      <view class="settle-bar__info">
        <text class="settle-bar__label">合计</text>
        <text class="settle-bar__amount">￥{{ money(totalAmount) }}</text>
      </view>
      <button class="settle-button" @tap="checkout">去结算</button>
    </view>
  </view>
</template>

<script>
import { clearCart, getCartSummary, removeCartItem, updateCartItem } from '@/api/cart.js'
import { money, productSpecText, qty } from '@/utils/format.js'
import { resolveFileUrl } from '@/utils/file-url.js'
import { hasCustomerSession } from '@/utils/session.js'
import { getSelectedWarehouse } from '@/utils/warehouse.js'

export default {
  data() {
    return {
      logged: false,
      loading: false,
      items: [],
      totalAmount: 0,
      totalQty: 0,
      selectedWarehouse: null
    }
  },
  computed: {
    selectedWarehouseId() {
      return this.selectedWarehouse && this.selectedWarehouse.id ? Number(this.selectedWarehouse.id) : ''
    }
  },
  onShow() {
    this.logged = hasCustomerSession()
    this.selectedWarehouse = getSelectedWarehouse()
    if (this.logged) {
      this.loadCart()
    } else {
      this.resetCart()
    }
  },
  methods: {
    money,
    productSpecText,
    qty,
    resetCart() {
      this.items = []
      this.totalAmount = 0
      this.totalQty = 0
    },
    loadCart() {
      this.loading = true
      getCartSummary({
        warehouseId: this.selectedWarehouseId || ''
      }).then((data) => {
        this.items = data && data.items ? data.items : []
        this.totalAmount = data && data.totalAmount ? data.totalAmount : 0
        this.totalQty = data && data.totalQty ? data.totalQty : 0
      }).finally(() => {
        this.loading = false
      })
    },
    productInitial(name) {
      return name ? String(name).slice(0, 1) : '货'
    },
    resolveImageUrl(url) {
      return resolveFileUrl(url)
    },
    changeQty(event) {
      const id = Number(event.currentTarget.dataset.id)
      const type = event.currentTarget.dataset.type
      const item = this.items.find((entry) => Number(entry.id) === id)
      if (!item) {
        return
      }
      const currentQty = Number(item.quantity || 0)
      const nextQty = type === 'plus' ? currentQty + 1 : currentQty - 1
      if (nextQty <= 0) {
        this.confirmRemove(id)
        return
      }
      updateCartItem(id, nextQty, this.selectedWarehouseId).then(() => {
        this.loadCart()
      })
    },
    removeItem(event) {
      const id = Number(event.currentTarget.dataset.id)
      this.confirmRemove(id)
    },
    confirmRemove(id) {
      uni.showModal({
        title: '移除商品',
        content: '确定从购物车中移除该商品吗？',
        success: (result) => {
          if (!result.confirm) {
            return
          }
          removeCartItem(id).then(() => {
            this.loadCart()
          })
        }
      })
    },
    handleClearCart() {
      if (this.items.length === 0) {
        return
      }
      uni.showModal({
        title: '清空购物车',
        content: '确定清空购物车中的所有商品吗？',
        success: (result) => {
          if (!result.confirm) {
            return
          }
          clearCart().then(() => {
            this.loadCart()
            uni.showToast({
              title: '已清空',
              icon: 'success'
            })
          })
        }
      })
    },
    checkout() {
      if (!this.selectedWarehouseId) {
        uni.navigateTo({
          url: '/pages/warehouse/select'
        })
        return
      }
      uni.navigateTo({
        url: '/pages/order/checkout'
      })
    },
    goLogin() {
      uni.navigateTo({
        url: '/pages/auth/login'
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
.cart-page {
  min-height: 100vh;
  padding: 24rpx 24rpx 150rpx;
}

.state-card {
  margin-top: 90rpx;
  padding: 70rpx 34rpx;
  border-radius: 30rpx;
  text-align: center;
  background: #ffffff;
  box-shadow: 0 12rpx 34rpx rgba(31, 41, 51, 0.06);
}

.state-card__icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 112rpx;
  height: 112rpx;
  border-radius: 36rpx;
  color: #1f6feb;
  background: #eef5ff;
  font-size: 40rpx;
  font-weight: 900;
}

.state-card__title {
  display: block;
  margin-top: 28rpx;
  font-size: 34rpx;
  font-weight: 800;
  color: #1f2933;
}

.state-card__desc {
  display: block;
  margin: 12rpx 0 34rpx;
  font-size: 25rpx;
  color: #7b8794;
}

.primary-button {
  width: 260rpx;
  height: 76rpx;
  line-height: 76rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 28rpx;
  font-weight: 800;
}

.cart-list__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18rpx;
}

.cart-list__title {
  color: #1f2933;
  font-size: 32rpx;
  font-weight: 900;
}

.cart-list__clear {
  color: #e11d48;
  font-size: 25rpx;
  font-weight: 700;
}

.cart-item {
  display: flex;
  margin-bottom: 18rpx;
  padding: 18rpx;
  border-radius: 26rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.cart-item__cover {
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  width: 140rpx;
  height: 140rpx;
  border-radius: 22rpx;
  color: #1f6feb;
  background: #eef5ff;
  font-size: 46rpx;
  font-weight: 900;
}

.cart-item__cover image {
  width: 100%;
  height: 100%;
}

.cart-item__body {
  flex: 1;
  min-width: 0;
  margin-left: 18rpx;
}

.cart-item__top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.cart-item__name {
  flex: 1;
  font-size: 29rpx;
  font-weight: 800;
  color: #1f2933;
  line-height: 1.35;
}

.cart-item__remove {
  margin-left: 16rpx;
  color: #98a2ad;
  font-size: 24rpx;
}

.cart-item__meta {
  display: block;
  margin-top: 10rpx;
  color: #7b8794;
  font-size: 23rpx;
}

.cart-item__bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 20rpx;
}

.cart-item__price {
  color: #f97316;
  font-size: 31rpx;
  font-weight: 900;
}

.stepper {
  display: flex;
  align-items: center;
  height: 58rpx;
  padding: 0 6rpx;
  border-radius: 999rpx;
  background: #f5f7fb;
}

.stepper__button {
  width: 46rpx;
  height: 46rpx;
  line-height: 42rpx;
  border-radius: 50%;
  color: #1f6feb;
  background: #ffffff;
  font-size: 28rpx;
}

.stepper__value {
  min-width: 58rpx;
  text-align: center;
  font-size: 25rpx;
  font-weight: 800;
}

.settle-bar {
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

.settle-bar__info {
  flex: 1;
}

.settle-bar__label {
  color: #7b8794;
  font-size: 24rpx;
}

.settle-bar__amount {
  margin-left: 8rpx;
  color: #f97316;
  font-size: 38rpx;
  font-weight: 900;
}

.settle-button {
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
