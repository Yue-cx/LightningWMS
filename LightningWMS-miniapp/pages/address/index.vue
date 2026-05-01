<template>
  <view class="address-page">
    <view v-if="addresses.length === 0 && !loading" class="empty-card">
      <text class="empty-card__title">暂无收货地址</text>
      <text class="empty-card__desc">添加地址后，下单时可直接选择。</text>
      <button class="primary-button" @tap="addAddress">新增地址</button>
    </view>

    <view v-for="item in addresses" :key="item.id" class="address-card">
      <view class="address-card__top">
        <text class="address-card__name">{{ item.receiverName }}</text>
        <text class="address-card__phone">{{ item.receiverPhone }}</text>
        <text v-if="item.defaultAddress" class="default-tag">默认</text>
      </view>
      <text class="address-card__text">{{ item.address }}</text>
      <view class="address-card__actions">
        <text :data-id="item.id" @tap="setDefault">设为默认</text>
        <text :data-id="item.id" @tap="editAddress">编辑</text>
        <text class="danger" :data-id="item.id" @tap="removeAddress">删除</text>
      </view>
    </view>

    <button v-if="addresses.length > 0" class="float-button" @tap="addAddress">新增地址</button>
  </view>
</template>

<script>
import { deleteAddress, listAddresses, setDefaultAddress } from '@/api/address.js'

export default {
  data() {
    return {
      addresses: [],
      loading: false
    }
  },
  onShow() {
    this.loadAddresses()
  },
  methods: {
    loadAddresses() {
      this.loading = true
      listAddresses().then((data) => {
        this.addresses = data || []
      }).finally(() => {
        this.loading = false
      })
    },
    addAddress() {
      uni.navigateTo({
        url: '/pages/address/edit'
      })
    },
    editAddress(event) {
      const id = event.currentTarget.dataset.id
      uni.navigateTo({
        url: '/pages/address/edit?id=' + id
      })
    },
    setDefault(event) {
      const id = event.currentTarget.dataset.id
      setDefaultAddress(id).then(() => {
        uni.showToast({
          title: '已设为默认',
          icon: 'success'
        })
        this.loadAddresses()
      })
    },
    removeAddress(event) {
      const id = event.currentTarget.dataset.id
      uni.showModal({
        title: '删除地址',
        content: '确定删除该收货地址吗？',
        success: (result) => {
          if (!result.confirm) {
            return
          }
          deleteAddress(id).then(() => {
            this.loadAddresses()
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.address-page {
  min-height: 100vh;
  padding: 24rpx 24rpx 150rpx;
}

.address-card {
  margin-bottom: 18rpx;
  padding: 26rpx;
  border-radius: 26rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.address-card__top {
  display: flex;
  align-items: center;
}

.address-card__name {
  color: #1f2933;
  font-size: 30rpx;
  font-weight: 900;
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
  margin-top: 14rpx;
  color: #52616f;
  font-size: 26rpx;
  line-height: 1.45;
}

.address-card__actions {
  display: flex;
  justify-content: flex-end;
  gap: 34rpx;
  margin-top: 22rpx;
  padding-top: 18rpx;
  border-top: 1rpx solid #edf1f7;
  color: #1f6feb;
  font-size: 25rpx;
}

.danger {
  color: #e11d48;
}

.empty-card {
  margin-top: 80rpx;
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

.primary-button,
.float-button {
  height: 76rpx;
  line-height: 76rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 28rpx;
  font-weight: 800;
}

.primary-button {
  width: 230rpx;
}

.float-button {
  position: fixed;
  right: 24rpx;
  bottom: calc(34rpx + env(safe-area-inset-bottom));
  left: 24rpx;
}
</style>
