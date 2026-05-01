<template>
  <view class="home-page">
    <swiper
      class="promo-swiper"
      indicator-dots
      autoplay
      circular
      :interval="3600"
      :duration="520"
      indicator-color="rgba(31, 111, 235, 0.22)"
      indicator-active-color="#1f6feb"
    >
      <swiper-item v-for="item in promoBanners" :key="item.title">
        <view class="promo-card" @tap="goProduct">
          <view class="promo-card__copy">
            <text class="promo-card__tag">{{ item.tag }}</text>
            <text class="promo-card__title">{{ item.title }}</text>
            <text class="promo-card__desc">{{ item.desc }}</text>
          </view>
          <view class="warehouse-art">
            <view class="warehouse-art__cloud warehouse-art__cloud--left"></view>
            <view class="warehouse-art__cloud warehouse-art__cloud--right"></view>
            <view class="warehouse-art__sign">仓</view>
            <view class="warehouse-art__roof"></view>
            <view class="warehouse-art__body">
              <view class="warehouse-art__door"></view>
              <view class="warehouse-art__shelf">
                <view></view>
                <view></view>
                <view></view>
                <view></view>
              </view>
            </view>
          </view>
        </view>
      </swiper-item>
    </swiper>

    <view class="hero-card">
      <image class="hero-card__background" src="/static/tabbar/home_background.png" mode="aspectFill"></image>

      <text class="hero-card__title">闪电到家</text>
      <text class="hero-card__subtitle">快速配送 · 准时送达 · 品质保障</text>

      <button class="hero-card__button" hover-class="button-hover" @tap="goProduct">
        <text>立即选购</text>
        <view class="hero-card__arrow">›</view>
      </button>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      promoBanners: [
        {
          tag: '仓配一体',
          title: '从仓库直达餐桌',
          desc: '商品下单后锁定库存，后台自动进入波次、拣货和出库流程。'
        },
        {
          tag: '分区选品',
          title: '各类生活用品一站购',
          desc: '按商品分类和仓库分区管理，常用好物浏览更清晰。'
        },
        {
          tag: '快速履约',
          title: '订单进度实时可见',
          desc: '已下单、拣货中、配送中、已完成，全流程状态同步。'
        }
      ]
    }
  },
  methods: {
    goProduct() {
      uni.switchTab({
        url: '/pages/product/index'
      })
    }
  }
}
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  padding: 24rpx 24rpx 34rpx;
  background: #f6f9ff;
}

.promo-swiper {
  height: 288rpx;
}

.promo-card {
  position: relative;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: space-between;
  overflow: hidden;
  height: 260rpx;
  padding: 34rpx 34rpx 30rpx;
  border: 1rpx solid rgba(148, 177, 225, 0.26);
  border-radius: 30rpx;
  background: #eef5ff;
  box-shadow: 0 18rpx 42rpx rgba(31, 41, 51, 0.08);
}

.promo-card__copy {
  position: relative;
  z-index: 2;
  display: flex;
  flex: 1;
  min-width: 0;
  flex-direction: column;
}

.promo-card__tag {
  align-self: flex-start;
  padding: 8rpx 18rpx;
  border-radius: 999rpx;
  color: #1f6feb;
  background: #dfeeff;
  font-size: 23rpx;
  font-weight: 900;
}

.promo-card__title {
  margin-top: 22rpx;
  color: #08275a;
  font-size: 40rpx;
  font-weight: 900;
  line-height: 1.2;
}

.promo-card__desc {
  display: block;
  overflow: hidden;
  margin-top: 14rpx;
  max-width: 410rpx;
  color: #52616f;
  font-size: 25rpx;
  line-height: 1.55;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.warehouse-art {
  position: relative;
  flex-shrink: 0;
  width: 238rpx;
  height: 188rpx;
  margin-left: 14rpx;
}

.warehouse-art__cloud {
  position: absolute;
  width: 68rpx;
  height: 32rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: 22rpx 0 0 rgba(255, 255, 255, 0.68);
}

.warehouse-art__cloud--left {
  top: 44rpx;
  left: -16rpx;
}

.warehouse-art__cloud--right {
  top: 14rpx;
  right: 4rpx;
}

.warehouse-art__sign {
  position: absolute;
  top: 0;
  right: 66rpx;
  z-index: 4;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 90rpx;
  height: 90rpx;
  border-radius: 24rpx;
  color: #ffffff;
  background: #2f79f5;
  font-size: 50rpx;
  font-weight: 900;
  box-shadow: 0 12rpx 22rpx rgba(47, 121, 245, 0.26);
}

.warehouse-art__roof {
  position: absolute;
  right: 0;
  bottom: 96rpx;
  z-index: 3;
  width: 200rpx;
  height: 32rpx;
  border-radius: 10rpx 10rpx 4rpx 4rpx;
  background: #2f79f5;
  transform: skewX(-14deg);
}

.warehouse-art__body {
  position: absolute;
  right: 8rpx;
  bottom: 10rpx;
  z-index: 2;
  width: 184rpx;
  height: 96rpx;
  border: 5rpx solid #2f79f5;
  border-radius: 10rpx 10rpx 4rpx 4rpx;
  background: #eaf2ff;
}

.warehouse-art__door {
  position: absolute;
  bottom: 0;
  left: 20rpx;
  width: 44rpx;
  height: 68rpx;
  border-radius: 6rpx 6rpx 0 0;
  background: #d58c43;
}

.warehouse-art__shelf {
  position: absolute;
  right: 18rpx;
  bottom: 16rpx;
  display: grid;
  grid-template-columns: repeat(2, 24rpx);
  gap: 8rpx;
}

.warehouse-art__shelf view {
  width: 24rpx;
  height: 18rpx;
  border-radius: 4rpx;
  background: #c07a32;
}

.hero-card {
  position: relative;
  overflow: hidden;
  margin-top: 28rpx;
  padding: 448rpx 42rpx 46rpx;
  border-radius: 32rpx;
  color: #ffffff;
  background: #1f6feb;
  box-shadow: 0 20rpx 48rpx rgba(31, 111, 235, 0.25);
}

.hero-card__background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 458rpx;
}

.hero-card__title {
  position: relative;
  z-index: 2;
  display: block;
  margin-top: 18rpx;
  font-size: 82rpx;
  font-weight: 900;
  line-height: 1.1;
  text-align: center;
}

.hero-card__subtitle {
  position: relative;
  z-index: 2;
  display: block;
  margin-top: 22rpx;
  font-size: 28rpx;
  font-weight: 800;
  letter-spacing: 2rpx;
  text-align: center;
}

.hero-card__button {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 94rpx;
  line-height: 94rpx;
  margin-top: 34rpx;
  border-radius: 999rpx;
  color: #1f6feb;
  background: #ffffff;
  font-size: 34rpx;
  font-weight: 900;
  box-shadow: 0 16rpx 30rpx rgba(15, 58, 129, 0.22);
}

.hero-card__button::after {
  border: 0;
}

.hero-card__arrow {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 54rpx;
  height: 54rpx;
  margin-left: 28rpx;
  border-radius: 50%;
  color: #ffffff;
  background: #2f79f5;
  font-size: 48rpx;
  font-weight: 900;
  line-height: 1;
}

.feature-panel {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14rpx;
  margin-top: 28rpx;
  padding: 20rpx;
  border-radius: 28rpx;
  background: #ffffff;
  box-shadow: 0 14rpx 34rpx rgba(31, 41, 51, 0.06);
}

.feature-card {
  display: flex;
  align-items: center;
  min-width: 0;
  flex-direction: column;
  padding: 20rpx 8rpx 18rpx;
  border-radius: 22rpx;
  text-align: center;
}

.feature-card--blue {
  background: #eef5ff;
}

.feature-card--green {
  background: #effcf4;
}

.feature-card--orange {
  background: #fff7ed;
}

.feature-card--purple {
  background: #f4f1ff;
}

.feature-card__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 60rpx;
  height: 60rpx;
  border-radius: 20rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 30rpx;
  font-weight: 900;
}

.feature-card--green .feature-card__icon {
  background: #22c55e;
}

.feature-card--orange .feature-card__icon {
  background: #f97316;
}

.feature-card--purple .feature-card__icon {
  background: #7c6ee6;
}

.feature-card__title {
  display: block;
  margin-top: 14rpx;
  color: #1f2933;
  font-size: 24rpx;
  font-weight: 900;
  line-height: 1.2;
}

.feature-card__desc {
  display: block;
  margin-top: 8rpx;
  color: #697586;
  font-size: 20rpx;
  line-height: 1.25;
}

.button-hover {
  opacity: 0.88;
}

@media (max-width: 360px) {
  .promo-card__title {
    font-size: 36rpx;
  }

  .warehouse-art {
    width: 210rpx;
    transform: scale(0.92);
    transform-origin: right center;
  }

  .hero-card__title {
    font-size: 72rpx;
  }

  .feature-card__title {
    font-size: 22rpx;
  }
}
</style>
