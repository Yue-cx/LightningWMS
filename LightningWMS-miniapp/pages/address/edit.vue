<template>
  <view class="edit-page">
    <view class="form-card">
      <view class="form-row">
        <text class="form-label">收货人</text>
        <input class="form-input" v-model="form.receiverName" placeholder="请输入收货人姓名" />
      </view>
      <view class="form-row">
        <text class="form-label">手机号</text>
        <input class="form-input" v-model="form.receiverPhone" type="number" maxlength="11" placeholder="请输入手机号" />
      </view>
      <view class="form-row form-row--textarea">
        <text class="form-label">详细地址</text>
        <textarea class="form-textarea" v-model="form.address" maxlength="255" placeholder="请输入详细收货地址" />
      </view>
      <view class="switch-row">
        <text class="form-label">设为默认</text>
        <switch :checked="form.defaultAddress" color="#1f6feb" @change="changeDefault" />
      </view>
    </view>

    <button class="save-button" :loading="saving" @tap="save">保存地址</button>
  </view>
</template>

<script>
import { getAddressDetail, saveAddress, updateAddress } from '@/api/address.js'

export default {
  data() {
    return {
      id: '',
      saving: false,
      form: {
        receiverName: '',
        receiverPhone: '',
        address: '',
        defaultAddress: false
      }
    }
  },
  onLoad(options) {
    this.id = options.id || ''
    if (this.id) {
      this.loadDetail()
    }
  },
  methods: {
    loadDetail() {
      getAddressDetail(this.id).then((data) => {
        this.form = Object.assign({}, this.form, data || {})
      })
    },
    changeDefault(event) {
      this.form.defaultAddress = Boolean(event.detail.value)
    },
    validate() {
      if (!this.form.receiverName.trim()) {
        return '请输入收货人姓名'
      }
      if (!/^1\d{10}$/.test(this.form.receiverPhone)) {
        return '请输入正确的手机号'
      }
      if (!this.form.address.trim()) {
        return '请输入详细地址'
      }
      return ''
    },
    save() {
      const message = this.validate()
      if (message) {
        uni.showToast({
          title: message,
          icon: 'none'
        })
        return
      }
      if (this.saving) {
        return
      }
      this.saving = true
      const payload = {
        receiverName: this.form.receiverName.trim(),
        receiverPhone: this.form.receiverPhone,
        address: this.form.address.trim(),
        defaultAddress: this.form.defaultAddress
      }
      const action = this.id ? updateAddress(this.id, payload) : saveAddress(payload)
      action.then(() => {
        uni.showToast({
          title: '保存成功',
          icon: 'success'
        })
        setTimeout(() => {
          uni.navigateBack()
        }, 350)
      }).finally(() => {
        this.saving = false
      })
    }
  }
}
</script>

<style scoped>
.edit-page {
  min-height: 100vh;
  padding: 24rpx;
}

.form-card {
  overflow: hidden;
  border-radius: 28rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.form-row,
.switch-row {
  display: flex;
  align-items: center;
  min-height: 104rpx;
  padding: 0 28rpx;
  border-bottom: 1rpx solid #edf1f7;
}

.form-row--textarea {
  align-items: flex-start;
  padding-top: 28rpx;
  padding-bottom: 28rpx;
}

.switch-row {
  justify-content: space-between;
  border-bottom: 0;
}

.form-label {
  width: 150rpx;
  color: #52616f;
  font-size: 27rpx;
  font-weight: 700;
}

.form-input,
.form-textarea {
  flex: 1;
  color: #1f2933;
  font-size: 27rpx;
}

.form-textarea {
  width: 100%;
  min-height: 150rpx;
  line-height: 1.45;
}

.save-button {
  height: 82rpx;
  line-height: 82rpx;
  margin-top: 34rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 30rpx;
  font-weight: 900;
}
</style>
