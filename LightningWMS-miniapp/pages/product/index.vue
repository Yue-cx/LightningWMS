<template>
  <view class="product-page">
    <view class="search-card">
      <input
        class="search-input"
        v-model="keyword"
        confirm-type="search"
        placeholder="搜索商品名称或 SKU"
        @confirm="search"
      />
      <button class="search-button" @tap="search">查询</button>
    </view>

    <view class="warehouse-selector" @tap="goWarehouseSelect">
      <view class="warehouse-selector__icon">仓</view>
      <view class="warehouse-selector__body">
        <view class="warehouse-selector__top">
          <text class="warehouse-selector__label">选择仓库</text>
          <text class="warehouse-selector__name">{{ selectedWarehouse ? selectedWarehouse.warehouseName : '请选择仓库' }}</text>
        </view>
        <text class="warehouse-selector__address">{{ warehouseAddressText }}</text>
      </view>
      <text class="warehouse-selector__arrow">></text>
    </view>

    <view class="product-main">
      <scroll-view scroll-y class="category-sidebar">
        <view
          class="category-chip"
          :class="currentCategoryId === 0 ? 'category-chip--active' : ''"
          data-id="0"
          @tap="selectCategory"
        >全部</view>
        <view
          v-for="item in categories"
          :key="item.id"
          class="category-chip"
          :class="currentCategoryId === item.id ? 'category-chip--active' : ''"
          :data-id="item.id"
          @tap="selectCategory"
        >{{ item.categoryName }}</view>
      </scroll-view>

      <view class="product-main__body">
        <view v-if="products.length === 0 && !loading" class="empty-card">
          <text class="empty-card__title">{{ emptyTitle }}</text>
          <text class="empty-card__desc">{{ emptyDesc }}</text>
        </view>

        <view class="product-list">
          <view
            v-for="item in products"
            :key="item.id"
            class="product-row"
            :data-id="item.id"
            @tap="goDetail"
          >
            <view class="product-row__cover">
              <image v-if="item.imageUrl" :src="resolveImageUrl(item.imageUrl)" mode="aspectFill"></image>
              <text v-else>{{ productInitial(item.productName) }}</text>
            </view>
            <view class="product-row__body">
              <view class="product-row__top">
                <text class="product-row__name">{{ item.productName }}</text>
                <text class="product-row__stock">库存 {{ qty(item.availableQty) }}</text>
              </view>
              <text class="product-row__meta">{{ productMetaText(item) }}</text>
              <view class="product-row__bottom">
                <text class="product-row__price">￥{{ money(item.salePrice) }}</text>
                <view class="cart-stepper">
                  <view
                    v-if="cartQuantity(item.id) > 0"
                    class="cart-stepper__button cart-stepper__button--minus"
                    :data-id="item.id"
                    @tap.stop="decreaseCart"
                  >
                    <view class="cart-stepper__line"></view>
                  </view>
                  <text v-if="cartQuantity(item.id) > 0" class="cart-stepper__qty">{{ qty(cartQuantity(item.id)) }}</text>
                  <view
                    class="cart-stepper__button cart-stepper__button--plus"
                    :class="{ 'cart-stepper__button--disabled': !canAddCart(item) }"
                    :data-id="item.id"
                    @tap.stop="increaseCart"
                  >
                    <view class="cart-stepper__line cart-stepper__line--plus"></view>
                  </view>
                </view>
              </view>
            </view>
          </view>
        </view>

        <view v-if="loading" class="load-tip">加载中...</view>
        <view v-if="!hasMore && products.length > 0" class="load-tip">已经到底了</view>
      </view>
    </view>

    <view v-if="cartPanelOpen && hasCartItems" class="mini-cart-panel">
      <view class="mini-cart-panel__header">
        <text class="mini-cart-panel__title">购物车</text>
        <view class="mini-cart-panel__actions">
          <text class="mini-cart-panel__clear" @tap="handleClearCart">清空购物车</text>
          <text class="mini-cart-panel__close" @tap="toggleCartPanel">收起</text>
        </view>
      </view>
      <scroll-view scroll-y class="mini-cart-list">
        <view v-for="item in cartItems" :key="item.id" class="mini-cart-item">
          <view class="mini-cart-item__cover">
            <image v-if="item.imageUrl" :src="resolveImageUrl(item.imageUrl)" mode="aspectFill"></image>
            <text v-else>{{ productInitial(item.productName) }}</text>
          </view>
          <view class="mini-cart-item__body">
            <text class="mini-cart-item__name">{{ item.productName }}</text>
            <text class="mini-cart-item__meta">{{ productSpecText(item) }}</text>
            <view class="mini-cart-item__bottom">
              <text class="mini-cart-item__price">￥{{ money(item.salePrice) }}</text>
              <view class="mini-cart-stepper">
                <view
                  class="mini-cart-stepper__button"
                  :data-id="item.id"
                  @tap.stop="decreaseCartItem"
                >
                  <view class="mini-cart-stepper__line"></view>
                </view>
                <text class="mini-cart-stepper__value">{{ qty(item.quantity) }}</text>
                <view
                  class="mini-cart-stepper__button mini-cart-stepper__button--plus"
                  :class="{ 'mini-cart-stepper__button--disabled': !cartItemCanAdd(item) }"
                  :data-id="item.id"
                  @tap.stop="increaseCartItem"
                >
                  <view class="mini-cart-stepper__line mini-cart-stepper__line--plus"></view>
                </view>
              </view>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>

    <view class="mini-cart-bar" @tap="toggleCartPanel">
      <view class="mini-cart-bar__icon">
        <text>车</text>
        <text v-if="hasCartItems" class="mini-cart-bar__badge">{{ qty(totalQty) }}</text>
      </view>
      <view class="mini-cart-bar__info">
        <text class="mini-cart-bar__title">{{ cartBarTitle }}</text>
        <text class="mini-cart-bar__desc">{{ cartBarDesc }}</text>
      </view>
      <button
        class="mini-cart-bar__button"
        :class="{ 'mini-cart-bar__button--disabled': cartActionDisabled }"
        :disabled="cartActionDisabled"
        @tap.stop="handleCartAction"
      >{{ logged ? '去结算' : '去登录' }}</button>
    </view>
  </view>
</template>

<script>
import { addCartItem, clearCart, getCartSummary, removeCartItem, updateCartItem } from '@/api/cart.js'
import { listCategories, pageProducts } from '@/api/product.js'
import { listWarehouses } from '@/api/warehouse.js'
import { money, productMetaText, productSpecText, qty } from '@/utils/format.js'
import { resolveFileUrl } from '@/utils/file-url.js'
import { hasCustomerSession } from '@/utils/session.js'
import { getSelectedWarehouse, setSelectedWarehouse } from '@/utils/warehouse.js'

export default {
  data() {
    return {
      categories: [],
      products: [],
      keyword: '',
      currentCategoryId: 0,
      current: 1,
      size: 10,
      total: 0,
      loading: false,
      logged: false,
      cartMap: {},
      cartItems: [],
      totalAmount: 0,
      totalQty: 0,
      cartPanelOpen: false,
      selectedWarehouse: null,
      warehouseLoading: false
    }
  },
  computed: {
    selectedWarehouseId() {
      return this.selectedWarehouse && this.selectedWarehouse.id ? Number(this.selectedWarehouse.id) : ''
    },
    warehouseAddressText() {
      if (this.warehouseLoading) {
        return '正在加载可用仓库...'
      }
      if (!this.selectedWarehouse) {
        return '选择仓库后，将展示该仓库的商品和库存'
      }
      return this.selectedWarehouse.address || '暂无仓库地址'
    },
    emptyTitle() {
      return this.selectedWarehouseId ? '当前仓库暂无可售商品' : '请先选择仓库'
    },
    emptyDesc() {
      return this.selectedWarehouseId ? '换个分类、关键词或仓库试试。' : '选择仓库后会按仓库库存展示商品。'
    },
    hasMore() {
      return this.products.length < this.total
    },
    hasCartItems() {
      return this.logged && this.cartItems.length > 0
    },
    cartActionDisabled() {
      return this.logged && this.cartItems.length === 0
    },
    cartBarTitle() {
      if (!this.logged) {
        return '登录后使用购物车'
      }
      if (Number(this.totalQty || 0) <= 0) {
        return '购物车为空'
      }
      return '已选 ' + this.qty(this.totalQty) + ' 件'
    },
    cartBarDesc() {
      if (!this.logged) {
        return '点击登录后同步购物车'
      }
      if (Number(this.totalQty || 0) <= 0) {
        return '添加商品后可在这里查看'
      }
      return '合计 ￥' + this.money(this.totalAmount)
    }
  },
  onLoad() {
    this.loadCategories()
  },
  onShow() {
    this.syncSelectedWarehouse().then((warehouseChanged) => {
      this.loadCartState()
      const selectedCategoryId = Number(uni.getStorageSync('LIGHTNING_SELECTED_CATEGORY_ID') || 0)
      if (selectedCategoryId && selectedCategoryId !== this.currentCategoryId) {
        this.currentCategoryId = selectedCategoryId
        uni.removeStorageSync('LIGHTNING_SELECTED_CATEGORY_ID')
        this.reloadProducts()
        return
      }
      if (warehouseChanged || this.products.length === 0) {
        this.reloadProducts()
      }
    })
  },
  onPullDownRefresh() {
    this.reloadProducts().finally(() => {
      uni.stopPullDownRefresh()
    })
  },
  onReachBottom() {
    if (!this.loading && this.hasMore) {
      this.current += 1
      this.loadProducts()
    }
  },
  methods: {
    money,
    productMetaText,
    productSpecText,
    qty,
    syncSelectedWarehouse() {
      const currentId = this.selectedWarehouseId
      const stored = getSelectedWarehouse()
      if (stored) {
        this.selectedWarehouse = stored
        return Promise.resolve(Number(currentId || 0) !== Number(stored.id || 0))
      }
      this.warehouseLoading = true
      return listWarehouses().then((data) => {
        const firstWarehouse = data && data.length ? setSelectedWarehouse(data[0]) : null
        this.selectedWarehouse = firstWarehouse
        return Boolean(firstWarehouse)
      }).catch(() => {
        this.selectedWarehouse = null
        return false
      }).finally(() => {
        this.warehouseLoading = false
      })
    },
    loadCategories() {
      listCategories().then((data) => {
        this.categories = data || []
      })
    },
    resetCartState() {
      this.cartMap = {}
      this.cartItems = []
      this.totalAmount = 0
      this.totalQty = 0
      this.cartPanelOpen = false
    },
    loadCartState() {
      this.logged = hasCustomerSession()
      if (!this.logged) {
        this.resetCartState()
        return Promise.resolve()
      }
      return getCartSummary({
        warehouseId: this.selectedWarehouseId || ''
      }).then((data) => {
        const nextMap = {}
        const items = data && data.items ? data.items : []
        items.forEach((item) => {
          nextMap[String(item.productId)] = {
            cartItemId: item.id,
            quantity: Number(item.quantity || 0)
          }
        })
        this.cartItems = items
        this.totalAmount = data && data.totalAmount ? data.totalAmount : 0
        this.totalQty = data && data.totalQty ? data.totalQty : 0
        this.cartMap = nextMap
        if (items.length === 0) {
          this.cartPanelOpen = false
        }
      }).catch(() => {
        this.resetCartState()
      })
    },
    refreshCartAfterChange(openPanel) {
      return this.loadCartState().then(() => {
        if (openPanel && this.cartItems.length > 0) {
          this.cartPanelOpen = true
        }
      })
    },
    reloadProducts() {
      this.current = 1
      this.products = []
      this.total = 0
      return this.loadProducts()
    },
    loadProducts() {
      if (!this.selectedWarehouseId) {
        this.products = []
        this.total = 0
        this.loading = false
        return Promise.resolve()
      }
      this.loading = true
      return pageProducts({
        current: this.current,
        size: this.size,
        categoryId: this.currentCategoryId || '',
        keyword: this.keyword,
        warehouseId: this.selectedWarehouseId
      }).then((data) => {
        const records = data && data.records ? data.records : []
        this.total = data && data.total ? Number(data.total) : records.length
        if (this.current === 1) {
          this.products = records
        } else {
          this.products = this.products.concat(records)
        }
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
    cartEntry(productId) {
      return this.cartMap[String(productId)] || null
    },
    cartQuantity(productId) {
      const entry = this.cartEntry(productId)
      return entry ? Number(entry.quantity || 0) : 0
    },
    canAddCart(product) {
      return Boolean(this.selectedWarehouseId) && Number(product.availableQty || 0) > this.cartQuantity(product.id)
    },
    cartItemCanAdd(item) {
      return Boolean(this.selectedWarehouseId) && Number(item.availableQty || 0) > Number(item.quantity || 0)
    },
    selectCategory(event) {
      this.currentCategoryId = Number(event.currentTarget.dataset.id || 0)
      this.reloadProducts()
    },
    search() {
      this.reloadProducts()
    },
    goDetail(event) {
      const id = event.currentTarget.dataset.id
      uni.navigateTo({
        url: '/pages/product/detail?id=' + id
      })
    },
    goWarehouseSelect() {
      uni.navigateTo({
        url: '/pages/warehouse/select'
      })
    },
    increaseCart(event) {
      if (!hasCustomerSession()) {
        uni.navigateTo({
          url: '/pages/auth/login'
        })
        return
      }
      const id = Number(event.currentTarget.dataset.id)
      if (!this.selectedWarehouseId) {
        uni.showToast({
          title: '请先选择仓库',
          icon: 'none'
        })
        return
      }
      const product = this.products.find((item) => Number(item.id) === id)
      if (product && !this.canAddCart(product)) {
        uni.showToast({
          title: '库存不足',
          icon: 'none'
        })
        return
      }
      addCartItem(id, 1, this.selectedWarehouseId).then(() => {
        this.refreshCartAfterChange(false)
      })
    },
    decreaseCart(event) {
      if (!hasCustomerSession()) {
        uni.navigateTo({
          url: '/pages/auth/login'
        })
        return
      }
      const id = Number(event.currentTarget.dataset.id)
      const entry = this.cartEntry(id)
      if (!entry || !entry.cartItemId) {
        return
      }
      const nextQty = Number(entry.quantity || 0) - 1
      const action = nextQty <= 0
        ? removeCartItem(entry.cartItemId)
        : updateCartItem(entry.cartItemId, nextQty, this.selectedWarehouseId)
      action.then(() => {
        this.refreshCartAfterChange(false)
      })
    },
    increaseCartItem(event) {
      const id = Number(event.currentTarget.dataset.id)
      const item = this.cartItems.find((entry) => Number(entry.id) === id)
      if (!item) {
        return
      }
      if (!this.cartItemCanAdd(item)) {
        uni.showToast({
          title: '库存不足',
          icon: 'none'
        })
        return
      }
      updateCartItem(id, Number(item.quantity || 0) + 1, this.selectedWarehouseId).then(() => {
        this.refreshCartAfterChange(true)
      })
    },
    decreaseCartItem(event) {
      const id = Number(event.currentTarget.dataset.id)
      const item = this.cartItems.find((entry) => Number(entry.id) === id)
      if (!item) {
        return
      }
      const nextQty = Number(item.quantity || 0) - 1
      const action = nextQty <= 0 ? removeCartItem(id) : updateCartItem(id, nextQty, this.selectedWarehouseId)
      action.then(() => {
        this.refreshCartAfterChange(false)
      })
    },
    handleClearCart() {
      if (!this.hasCartItems) {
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
            this.refreshCartAfterChange(false)
            uni.showToast({
              title: '已清空',
              icon: 'success'
            })
          })
        }
      })
    },
    toggleCartPanel() {
      if (!this.logged) {
        uni.navigateTo({
          url: '/pages/auth/login'
        })
        return
      }
      if (this.cartItems.length === 0) {
        uni.showToast({
          title: '购物车还是空的',
          icon: 'none'
        })
        return
      }
      this.cartPanelOpen = !this.cartPanelOpen
    },
    handleCartAction() {
      if (!this.logged) {
        uni.navigateTo({
          url: '/pages/auth/login'
        })
        return
      }
      if (this.cartItems.length === 0) {
        return
      }
      if (!this.selectedWarehouseId) {
        uni.showToast({
          title: '请先选择仓库',
          icon: 'none'
        })
        return
      }
      uni.navigateTo({
        url: '/pages/order/checkout'
      })
    }
  }
}
</script>

<style scoped>
.product-page {
  padding: 24rpx 24rpx calc(190rpx + env(safe-area-inset-bottom));
}

.search-card {
  display: flex;
  align-items: center;
  padding: 16rpx;
  border-radius: 24rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.search-input {
  flex: 1;
  height: 70rpx;
  padding: 0 22rpx;
  border-radius: 18rpx;
  background: #f5f7fb;
  font-size: 26rpx;
}

.search-button {
  width: 126rpx;
  height: 70rpx;
  line-height: 70rpx;
  margin-left: 14rpx;
  border-radius: 18rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 26rpx;
}

.warehouse-selector {
  display: flex;
  align-items: center;
  margin-top: 18rpx;
  padding: 20rpx;
  border-radius: 24rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.warehouse-selector__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 72rpx;
  height: 72rpx;
  border-radius: 22rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 27rpx;
  font-weight: 900;
}

.warehouse-selector__body {
  flex: 1;
  min-width: 0;
  margin-left: 18rpx;
}

.warehouse-selector__top {
  display: flex;
  align-items: center;
  gap: 14rpx;
}

.warehouse-selector__label {
  flex-shrink: 0;
  color: #7b8794;
  font-size: 23rpx;
}

.warehouse-selector__name {
  overflow: hidden;
  color: #1f2933;
  font-size: 29rpx;
  font-weight: 900;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.warehouse-selector__address {
  display: block;
  overflow: hidden;
  margin-top: 8rpx;
  color: #52616f;
  font-size: 23rpx;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.warehouse-selector__arrow {
  margin-left: 16rpx;
  color: #98a2ad;
  font-size: 36rpx;
  font-weight: 800;
}

.product-main {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  margin-top: 22rpx;
}

.category-sidebar {
  flex-shrink: 0;
  width: 146rpx;
  height: calc(100vh - 370rpx);
}

.product-main__body {
  flex: 1;
  min-width: 0;
}

.category-chip {
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 72rpx;
  margin-bottom: 14rpx;
  padding: 12rpx 14rpx;
  border-radius: 18rpx;
  color: #52616f;
  background: #ffffff;
  font-size: 24rpx;
  line-height: 1.25;
  text-align: center;
  box-shadow: 0 8rpx 22rpx rgba(31, 41, 51, 0.04);
}

.category-chip--active {
  color: #ffffff;
  background: #1f6feb;
  font-weight: 700;
}

.product-list {
  margin-top: 0;
}

.product-row {
  display: flex;
  min-height: 166rpx;
  margin-bottom: 18rpx;
  padding: 14rpx;
  border-radius: 24rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.product-row__cover {
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  flex-shrink: 0;
  width: 124rpx;
  height: 124rpx;
  border-radius: 20rpx;
  color: #1f6feb;
  background: #eef5ff;
  font-size: 44rpx;
  font-weight: 800;
}

.product-row__cover image {
  width: 100%;
  height: 100%;
}

.product-row__body {
  flex: 1;
  min-width: 0;
  margin-left: 16rpx;
}

.product-row__top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.product-row__name {
  flex: 1;
  font-size: 28rpx;
  font-weight: 800;
  color: #1f2933;
  line-height: 1.35;
}

.product-row__stock {
  margin-left: 10rpx;
  font-size: 22rpx;
  color: #7b8794;
}

.product-row__meta {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #7b8794;
}

.product-row__bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16rpx;
}

.product-row__price {
  font-size: 30rpx;
  font-weight: 800;
  color: #f97316;
}

.cart-stepper {
  display: flex;
  align-items: center;
  min-width: 152rpx;
  justify-content: flex-end;
}

.cart-stepper__button {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 52rpx;
  height: 52rpx;
  margin: 0;
  padding: 0;
  border-radius: 50%;
  font-weight: 800;
}

.cart-stepper__button--plus {
  color: #ffffff;
  background: #1f6feb;
}

.cart-stepper__button--minus {
  color: #1f6feb;
  background: #eef5ff;
}

.cart-stepper__button--disabled {
  opacity: 0.45;
}

.cart-stepper__line,
.cart-stepper__line::after {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 20rpx;
  height: 4rpx;
  border-radius: 999rpx;
  background: currentColor;
  transform: translate(-50%, -50%);
  content: '';
}

.cart-stepper__line--plus::after {
  transform: translate(-50%, -50%) rotate(90deg);
}

.cart-stepper__qty {
  min-width: 48rpx;
  text-align: center;
  color: #1f2933;
  font-size: 27rpx;
  font-weight: 800;
}

.empty-card {
  margin-top: 28rpx;
  padding: 70rpx 28rpx;
  border-radius: 26rpx;
  text-align: center;
  background: #ffffff;
}

.empty-card__title {
  display: block;
  font-size: 30rpx;
  font-weight: 700;
  color: #1f2933;
}

.empty-card__desc {
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #7b8794;
}

.load-tip {
  padding: 26rpx 0;
  text-align: center;
  font-size: 24rpx;
  color: #98a2ad;
}

.mini-cart-panel {
  position: fixed;
  right: 24rpx;
  bottom: calc(128rpx + env(safe-area-inset-bottom));
  left: 24rpx;
  z-index: 20;
  box-sizing: border-box;
  overflow: hidden;
  max-height: 560rpx;
  border-radius: 30rpx;
  background: #ffffff;
  box-shadow: 0 -12rpx 42rpx rgba(31, 41, 51, 0.14);
}

.mini-cart-panel__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 26rpx 18rpx;
  border-bottom: 1rpx solid #eef2f7;
}

.mini-cart-panel__title {
  color: #1f2933;
  font-size: 30rpx;
  font-weight: 900;
}

.mini-cart-panel__actions {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.mini-cart-panel__clear {
  color: #e11d48;
  font-size: 24rpx;
}

.mini-cart-panel__close {
  color: #7b8794;
  font-size: 24rpx;
}

.mini-cart-list {
  box-sizing: border-box;
  width: 100%;
  max-height: 452rpx;
  padding: 0 30rpx 18rpx 22rpx;
}

.mini-cart-item {
  box-sizing: border-box;
  display: flex;
  width: 100%;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f0f3f7;
}

.mini-cart-item:last-child {
  border-bottom: 0;
}

.mini-cart-item__cover {
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  width: 96rpx;
  height: 96rpx;
  border-radius: 18rpx;
  color: #1f6feb;
  background: #eef5ff;
  font-size: 34rpx;
  font-weight: 900;
}

.mini-cart-item__cover image {
  width: 100%;
  height: 100%;
}

.mini-cart-item__body {
  flex: 1;
  min-width: 0;
  margin-left: 16rpx;
}

.mini-cart-item__name {
  display: block;
  overflow: hidden;
  color: #1f2933;
  font-size: 27rpx;
  font-weight: 800;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.mini-cart-item__meta {
  display: block;
  margin-top: 6rpx;
  color: #7b8794;
  font-size: 22rpx;
}

.mini-cart-item__bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  margin-top: 12rpx;
  padding-right: 8rpx;
}

.mini-cart-item__price {
  flex-shrink: 0;
  color: #f97316;
  font-size: 27rpx;
  font-weight: 900;
}

.mini-cart-stepper {
  box-sizing: border-box;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-width: 136rpx;
  height: 52rpx;
  padding: 0 5rpx;
  border-radius: 999rpx;
  background: #f5f7fb;
}

.mini-cart-stepper__button {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40rpx;
  height: 40rpx;
  margin: 0;
  padding: 0;
  border-radius: 50%;
  color: #1f6feb;
  background: #ffffff;
  font-weight: 800;
}

.mini-cart-stepper__button--plus {
  color: #ffffff;
  background: #1f6feb;
}

.mini-cart-stepper__button--disabled {
  opacity: 0.45;
}

.mini-cart-stepper__line,
.mini-cart-stepper__line::after {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 16rpx;
  height: 4rpx;
  border-radius: 999rpx;
  background: currentColor;
  transform: translate(-50%, -50%);
  content: '';
}

.mini-cart-stepper__line--plus::after {
  transform: translate(-50%, -50%) rotate(90deg);
}

.mini-cart-stepper__value {
  min-width: 44rpx;
  text-align: center;
  color: #1f2933;
  font-size: 24rpx;
  font-weight: 800;
}

.mini-cart-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 21;
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
  background: #ffffff;
  box-shadow: 0 -10rpx 32rpx rgba(31, 41, 51, 0.1);
}

.mini-cart-bar__icon {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 78rpx;
  height: 78rpx;
  border-radius: 26rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 28rpx;
  font-weight: 900;
}

.mini-cart-bar__badge {
  position: absolute;
  top: -10rpx;
  right: -10rpx;
  min-width: 32rpx;
  height: 32rpx;
  padding: 0 8rpx;
  border: 4rpx solid #ffffff;
  border-radius: 999rpx;
  color: #ffffff;
  background: #f97316;
  font-size: 19rpx;
  line-height: 32rpx;
  text-align: center;
}

.mini-cart-bar__info {
  flex: 1;
  min-width: 0;
  margin-left: 18rpx;
}

.mini-cart-bar__title {
  display: block;
  color: #1f2933;
  font-size: 29rpx;
  font-weight: 900;
}

.mini-cart-bar__desc {
  display: block;
  margin-top: 4rpx;
  color: #7b8794;
  font-size: 23rpx;
}

.mini-cart-bar__button {
  width: 178rpx;
  height: 70rpx;
  line-height: 70rpx;
  margin: 0;
  border-radius: 999rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 27rpx;
  font-weight: 800;
}

.mini-cart-bar__button::after {
  border: 0;
}

.mini-cart-bar__button--disabled {
  color: #98a2ad;
  background: #eef2f7;
}
</style>
