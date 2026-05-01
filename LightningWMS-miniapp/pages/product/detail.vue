<template>
  <view class="detail-page">
    <view v-if="product" class="detail-card">
      <view class="cover">
        <image v-if="product.imageUrl" :src="resolveImageUrl(product.imageUrl)" mode="aspectFill"></image>
        <text v-else>{{ productInitial(product.productName) }}</text>
      </view>
      <view class="content">
        <text class="name">{{ product.productName }}</text>
        <text class="meta">{{ productMetaText(product) }}</text>
        <view class="price-row">
          <text class="price">￥{{ money(product.salePrice) }}</text>
          <text class="stock">可售库存 {{ qty(product.availableQty) }}</text>
        </view>
      </view>
    </view>

    <view v-if="product" class="info-card">
      <view class="info-row" @tap="goWarehouseSelect">
        <text class="info-row__label">当前仓库</text>
        <text class="info-row__value">{{ selectedWarehouse ? selectedWarehouse.warehouseName : '请选择仓库' }}</text>
      </view>
      <view class="info-row">
        <text class="info-row__label">SKU</text>
        <text class="info-row__value">{{ product.skuCode || '-' }}</text>
      </view>
      <view class="info-row">
        <text class="info-row__label">保质期</text>
        <text class="info-row__value">{{ product.shelfLifeDays ? product.shelfLifeDays + ' 天' : '未设置' }}</text>
      </view>
      <view class="info-row">
        <text class="info-row__label">商品说明</text>
        <text class="info-row__value">{{ product.remark || '暂无说明' }}</text>
      </view>
    </view>

    <view class="bottom-bar" v-if="product">
      <view class="stepper">
        <button class="stepper__button" data-type="minus" @tap="changeQty">-</button>
        <text class="stepper__value">{{ quantity }}</text>
        <button class="stepper__button" data-type="plus" @tap="changeQty">+</button>
      </view>
      <button class="submit-button" @tap="addCart">加入购物车</button>
    </view>
  </view>
</template>

<script>
import { addCartItem } from '@/api/cart.js'
import { getProductDetail } from '@/api/product.js'
import { money, productMetaText, qty } from '@/utils/format.js'
import { resolveFileUrl } from '@/utils/file-url.js'
import { hasCustomerSession } from '@/utils/session.js'
import { getSelectedWarehouse } from '@/utils/warehouse.js'

export default {
  data() {
    return {
      id: '',
      product: null,
      quantity: 1,
      selectedWarehouse: null
    }
  },
  onLoad(options) {
    this.id = options.id || ''
    this.selectedWarehouse = getSelectedWarehouse()
    this.loadDetail()
  },
  onShow() {
    const warehouse = getSelectedWarehouse()
    const oldId = this.selectedWarehouse && this.selectedWarehouse.id ? Number(this.selectedWarehouse.id) : 0
    const newId = warehouse && warehouse.id ? Number(warehouse.id) : 0
    this.selectedWarehouse = warehouse
    if (oldId !== newId && this.id) {
      this.loadDetail()
    }
  },
  methods: {
    money,
    productMetaText,
    qty,
    loadDetail() {
      if (!this.id) {
        return
      }
      getProductDetail(this.id, {
        warehouseId: this.selectedWarehouse && this.selectedWarehouse.id ? this.selectedWarehouse.id : ''
      }).then((data) => {
        this.product = data
        const availableQty = Number(this.product && this.product.availableQty ? this.product.availableQty : 0)
        if (availableQty > 0 && this.quantity > availableQty) {
          this.quantity = availableQty
        }
      })
    },
    productInitial(name) {
      return name ? String(name).slice(0, 1) : '货'
    },
    resolveImageUrl(url) {
      return resolveFileUrl(url)
    },
    changeQty(event) {
      const type = event.currentTarget.dataset.type
      if (type === 'minus') {
        this.quantity = Math.max(1, this.quantity - 1)
      } else {
        const availableQty = Number(this.product && this.product.availableQty ? this.product.availableQty : 0)
        if (availableQty <= 0 || this.quantity >= availableQty) {
          uni.showToast({
            title: '库存不足',
            icon: 'none'
          })
          return
        }
        this.quantity += 1
      }
    },
    goWarehouseSelect() {
      uni.navigateTo({
        url: '/pages/warehouse/select'
      })
    },
    addCart() {
      if (!hasCustomerSession()) {
        uni.navigateTo({
          url: '/pages/auth/login'
        })
        return
      }
      if (!this.selectedWarehouse || !this.selectedWarehouse.id) {
        uni.showToast({
          title: '请先选择仓库',
          icon: 'none'
        })
        this.goWarehouseSelect()
        return
      }
      if (Number(this.product.availableQty || 0) < Number(this.quantity || 0)) {
        uni.showToast({
          title: '库存不足',
          icon: 'none'
        })
        return
      }
      addCartItem(Number(this.id), this.quantity, this.selectedWarehouse.id).then(() => {
        uni.showToast({
          title: '已加入购物车',
          icon: 'success'
        })
      })
    }
  }
}
</script>

<style scoped>
.detail-page {
  min-height: 100vh;
  padding: 24rpx 24rpx 150rpx;
}

.detail-card,
.info-card {
  overflow: hidden;
  border-radius: 28rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.cover {
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  height: 420rpx;
  color: #1f6feb;
  background: linear-gradient(145deg, #e9f2ff, #f7fbff);
  font-size: 110rpx;
  font-weight: 900;
}

.cover image {
  width: 100%;
  height: 100%;
}

.content {
  padding: 28rpx;
}

.name {
  display: block;
  font-size: 40rpx;
  font-weight: 900;
  color: #1f2933;
  line-height: 1.35;
}

.meta {
  display: block;
  margin-top: 14rpx;
  font-size: 25rpx;
  color: #7b8794;
}

.price-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 26rpx;
}

.price {
  font-size: 42rpx;
  font-weight: 900;
  color: #f97316;
}

.stock {
  font-size: 24rpx;
  color: #7b8794;
}

.info-card {
  margin-top: 22rpx;
  padding: 8rpx 28rpx;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 26rpx 0;
  border-bottom: 1rpx solid #edf1f7;
}

.info-row:last-child {
  border-bottom: 0;
}

.info-row__label {
  width: 150rpx;
  color: #7b8794;
  font-size: 26rpx;
}

.info-row__value {
  flex: 1;
  color: #1f2933;
  text-align: right;
  font-size: 26rpx;
  line-height: 1.45;
}

.bottom-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  display: flex;
  align-items: center;
  padding: 20rpx 24rpx calc(20rpx + env(safe-area-inset-bottom));
  background: #ffffff;
  box-shadow: 0 -12rpx 30rpx rgba(31, 41, 51, 0.08);
}

.stepper {
  display: flex;
  align-items: center;
  height: 76rpx;
  padding: 0 10rpx;
  border-radius: 999rpx;
  background: #f5f7fb;
}

.stepper__button {
  width: 58rpx;
  height: 58rpx;
  line-height: 54rpx;
  border-radius: 50%;
  color: #1f6feb;
  background: #ffffff;
  font-size: 34rpx;
}

.stepper__value {
  min-width: 66rpx;
  text-align: center;
  font-size: 28rpx;
  font-weight: 800;
}

.submit-button {
  flex: 1;
  height: 76rpx;
  line-height: 76rpx;
  margin-left: 18rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 28rpx;
  font-weight: 800;
}
</style>
