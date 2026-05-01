<template>
  <view class="login-page">
    <view class="login-card">
      <view class="logo">
        <text>闪</text>
      </view>
      <text class="title">微信一键登录</text>
      <text class="desc">登录后可同步购物车、地址和订单进度。</text>
      <button class="wechat-button" :loading="loading" @tap="loginByWechat">微信登录</button>
      <button class="ghost-button" @tap="goHome">暂不登录，先逛逛</button>
    </view>
  </view>
</template>

<script>
import { wechatLogin } from '@/api/auth.js'
import { saveCustomerSession } from '@/utils/session.js'

export default {
  data() {
    return {
      loading: false
    }
  },
  methods: {
    loginByWechat() {
      if (this.loading) {
        return
      }
      this.loading = true
      uni.login({
        provider: 'weixin',
        success: (loginResult) => {
          if (!loginResult.code) {
            this.loading = false
            uni.showToast({
              title: '未获取到微信登录凭证',
              icon: 'none'
            })
            return
          }
          wechatLogin(loginResult.code).then((data) => {
            saveCustomerSession(data)
            uni.showToast({
              title: '登录成功',
              icon: 'success'
            })
            setTimeout(() => {
              uni.switchTab({
                url: '/pages/profile/index'
              })
            }, 350)
          }).finally(() => {
            this.loading = false
          })
        },
        fail: () => {
          this.loading = false
          uni.showToast({
            title: '微信登录失败，请重试',
            icon: 'none'
          })
        }
      })
    },
    goHome() {
      uni.switchTab({
        url: '/pages/home/index'
      })
    }
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 40rpx 28rpx;
  background: linear-gradient(180deg, #eef5ff 0%, #f5f7fb 42%, #f5f7fb 100%);
}

.login-card {
  width: 100%;
  padding: 64rpx 42rpx 46rpx;
  border-radius: 34rpx;
  text-align: center;
  background: #ffffff;
  box-shadow: 0 24rpx 70rpx rgba(31, 111, 235, 0.13);
}

.logo {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 128rpx;
  height: 128rpx;
  border-radius: 40rpx;
  color: #ffffff;
  background: linear-gradient(135deg, #1f6feb, #58a6ff);
  font-size: 58rpx;
  font-weight: 900;
}

.title {
  display: block;
  margin-top: 34rpx;
  font-size: 42rpx;
  font-weight: 900;
  color: #1f2933;
}

.desc {
  display: block;
  margin: 16rpx 0 48rpx;
  font-size: 26rpx;
  color: #7b8794;
}

.wechat-button {
  height: 82rpx;
  line-height: 82rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 30rpx;
  font-weight: 800;
}

.ghost-button {
  height: 76rpx;
  line-height: 76rpx;
  margin-top: 18rpx;
  border-radius: 999rpx;
  color: #52616f;
  background: #f5f7fb;
  font-size: 27rpx;
}
</style>

