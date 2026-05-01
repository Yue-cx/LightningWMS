<template>
  <view class="warehouse-page">
    <view class="map-panel">
      <view class="map-panel__head">
        <view>
          <text class="map-panel__eyebrow">当前位置</text>
          <text class="map-panel__title">{{ locationText }}</text>
        </view>
        <button class="map-panel__button" @tap="locate">重新定位</button>
      </view>
      <map
        id="warehouseMap"
        class="map-panel__canvas"
        :latitude="mapCenter.latitude"
        :longitude="mapCenter.longitude"
        :scale="mapScale"
        :markers="mapMarkers"
        :include-points="mapIncludePoints"
        show-location
        @markertap="handleMarkerTap"
      />
    </view>

    <view class="search-card">
      <input
        class="search-input"
        v-model="keyword"
        confirm-type="search"
        placeholder="搜索仓库名称或地址"
      />
    </view>

    <view class="section-title">
      <text>附近仓库</text>
    </view>

    <view v-if="filteredWarehouses.length === 0 && !loading" class="empty-card">
      <text class="empty-card__title">暂无可选仓库</text>
      <text class="empty-card__desc">请先在后台新增并启用仓库。</text>
    </view>

    <view class="warehouse-list">
      <view
        v-for="item in filteredWarehouses"
        :key="item.id"
        class="warehouse-card"
        :class="isSelected(item) ? 'warehouse-card--active' : ''"
        :data-id="item.id"
        @tap="selectWarehouse"
      >
        <view class="warehouse-card__icon">仓</view>
        <view class="warehouse-card__body">
          <view class="warehouse-card__top">
            <text class="warehouse-card__name">{{ item.warehouseName }}</text>
            <text class="warehouse-card__distance">{{ item.distanceText }}</text>
          </view>
          <text class="warehouse-card__address">{{ item.address || '暂无仓库地址' }}</text>
          <text class="warehouse-card__meta">{{ item.warehouseCode || '未设置编码' }}</text>
        </view>
        <text v-if="isSelected(item)" class="warehouse-card__checked">已选</text>
      </view>
    </view>

    <view v-if="loading" class="load-tip">加载中...</view>
  </view>
</template>

<script>
import { listWarehouses } from '@/api/warehouse.js'
import {
  calcDistanceMeters,
  formatDistance,
  getSelectedWarehouse,
  normalizeWarehouse,
  setSelectedWarehouse
} from '@/utils/warehouse.js'

export default {
  data() {
    return {
      keyword: '',
      loading: false,
      warehouses: [],
      selectedWarehouse: null,
      userLocation: null,
      locationText: '定位中...',
      mapCenter: {
        latitude: 22.5431,
        longitude: 114.0579
      },
      mapScale: 13
    }
  },
  computed: {
    mapMarkers() {
      const markers = []
      if (this.userLocation) {
        markers.push({
          id: 0,
          latitude: this.userLocation.latitude,
          longitude: this.userLocation.longitude,
          title: '我的位置',
          iconPath: '/static/tabbar/home-active.png',
          width: 30,
          height: 30,
          callout: {
            content: '我的位置',
            color: '#ffffff',
            bgColor: '#1f6feb',
            padding: 8,
            borderRadius: 8,
            display: 'BYCLICK'
          }
        })
      }
      this.warehouses.forEach((item) => {
        if (item.latitude === null || item.longitude === null) {
          return
        }
        const selected = this.isSelected(item)
        markers.push({
          id: Number(item.id),
          latitude: Number(item.latitude),
          longitude: Number(item.longitude),
          title: item.warehouseName || '仓库',
          iconPath: '/static/tabbar/category-active.png',
          width: selected ? 38 : 32,
          height: selected ? 38 : 32,
          callout: {
            content: (item.warehouseName || '仓库') + '\n' + (item.distanceText || '距离未知'),
            color: selected ? '#ffffff' : '#1f2933',
            bgColor: selected ? '#1f6feb' : '#ffffff',
            padding: 8,
            borderRadius: 8,
            display: selected ? 'ALWAYS' : 'BYCLICK'
          },
          label: {
            content: '仓',
            color: '#ffffff',
            fontSize: 12,
            bgColor: selected ? '#f97316' : '#1f6feb',
            borderRadius: 14,
            padding: 5,
            textAlign: 'center'
          }
        })
      })
      return markers
    },
    mapIncludePoints() {
      const points = []
      if (this.userLocation) {
        points.push({
          latitude: this.userLocation.latitude,
          longitude: this.userLocation.longitude
        })
      }
      this.warehouses.forEach((item) => {
        if (item.latitude === null || item.longitude === null) {
          return
        }
        points.push({
          latitude: Number(item.latitude),
          longitude: Number(item.longitude)
        })
      })
      return points
    },
    filteredWarehouses() {
      const keyword = String(this.keyword || '').trim().toLowerCase()
      let records = this.warehouses
      if (keyword) {
        records = records.filter((item) => {
          return String(item.warehouseName || '').toLowerCase().indexOf(keyword) >= 0
            || String(item.address || '').toLowerCase().indexOf(keyword) >= 0
            || String(item.warehouseCode || '').toLowerCase().indexOf(keyword) >= 0
        })
      }
      return records
    }
  },
  onLoad() {
    this.selectedWarehouse = getSelectedWarehouse()
    this.loadWarehouses()
    this.locate()
  },
  onPullDownRefresh() {
    this.loadWarehouses().finally(() => {
      uni.stopPullDownRefresh()
    })
  },
  methods: {
    loadWarehouses() {
      this.loading = true
      return listWarehouses().then((data) => {
        this.warehouses = (data || []).map((item) => normalizeWarehouse(item)).filter(Boolean)
        this.decorateWarehouses()
      }).finally(() => {
        this.loading = false
      })
    },
    locate() {
      this.locationText = '定位中...'
      uni.getLocation({
        type: 'gcj02',
        success: (result) => {
          this.userLocation = {
            latitude: Number(result.latitude),
            longitude: Number(result.longitude)
          }
          this.mapCenter = {
            latitude: this.userLocation.latitude,
            longitude: this.userLocation.longitude
          }
          this.mapScale = 14
          this.locationText = '已获取当前位置'
          this.decorateWarehouses()
        },
        fail: () => {
          this.userLocation = null
          this.locationText = '未获取定位，按仓库排序'
          this.decorateWarehouses()
          this.focusFirstWarehouse()
        }
      })
    },
    decorateWarehouses() {
      this.warehouses = this.warehouses.map((item) => {
        const normalized = normalizeWarehouse(item)
        const distance = calcDistanceMeters(this.userLocation, normalized)
        return Object.assign({}, normalized, {
          distance,
          distanceText: formatDistance(distance),
          distanceSort: distance === null ? Number.MAX_SAFE_INTEGER : distance
        })
      }).sort((left, right) => {
        if (left.distanceSort !== right.distanceSort) {
          return left.distanceSort - right.distanceSort
        }
        return Number(left.id || 0) - Number(right.id || 0)
      })
      if (!this.userLocation) {
        this.focusFirstWarehouse()
      }
    },
    focusFirstWarehouse() {
      const warehouse = this.warehouses.find((item) => item.latitude !== null && item.longitude !== null)
      if (!warehouse) {
        return
      }
      this.mapCenter = {
        latitude: Number(warehouse.latitude),
        longitude: Number(warehouse.longitude)
      }
      this.mapScale = 12
    },
    handleMarkerTap(event) {
      const markerId = Number(event.detail.markerId)
      if (!markerId) {
        return
      }
      const warehouse = this.warehouses.find((item) => Number(item.id) === markerId)
      if (!warehouse) {
        return
      }
      this.selectedWarehouse = setSelectedWarehouse(warehouse)
      this.mapCenter = {
        latitude: Number(warehouse.latitude),
        longitude: Number(warehouse.longitude)
      }
      this.mapScale = 15
    },
    isSelected(item) {
      return this.selectedWarehouse && Number(this.selectedWarehouse.id) === Number(item.id)
    },
    selectWarehouse(event) {
      const id = Number(event.currentTarget.dataset.id)
      const warehouse = this.warehouses.find((item) => Number(item.id) === id)
      if (!warehouse) {
        return
      }
      this.selectedWarehouse = setSelectedWarehouse(warehouse)
      uni.showToast({
        title: '已切换仓库',
        icon: 'success'
      })
      setTimeout(() => {
        uni.navigateBack()
      }, 300)
    }
  }
}
</script>

<style scoped>
.warehouse-page {
  min-height: 100vh;
  padding: 24rpx;
}

.map-panel {
  overflow: hidden;
  border-radius: 30rpx;
  background: #ffffff;
  box-shadow: 0 12rpx 34rpx rgba(31, 41, 51, 0.06);
}

.map-panel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 26rpx;
}

.map-panel__eyebrow {
  display: block;
  color: #7b8794;
  font-size: 23rpx;
}

.map-panel__title {
  display: block;
  margin-top: 8rpx;
  color: #1f2933;
  font-size: 32rpx;
  font-weight: 900;
}

.map-panel__button {
  width: 150rpx;
  height: 62rpx;
  line-height: 62rpx;
  margin: 0;
  border-radius: 999rpx;
  color: #1f6feb;
  background: #eef5ff;
  font-size: 24rpx;
  font-weight: 800;
}

.map-panel__button::after {
  border: 0;
}

.map-panel__canvas {
  display: block;
  width: 100%;
  height: 380rpx;
  background: #eaf2fb;
}

.search-card {
  margin-top: 22rpx;
  padding: 14rpx;
  border-radius: 24rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.search-input {
  height: 72rpx;
  padding: 0 24rpx;
  border-radius: 18rpx;
  background: #f5f7fb;
  font-size: 26rpx;
}

.section-title {
  margin: 28rpx 0 18rpx;
  color: #1f2933;
  font-size: 32rpx;
  font-weight: 900;
}

.warehouse-list {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.warehouse-card {
  position: relative;
  display: flex;
  padding: 22rpx;
  border: 2rpx solid transparent;
  border-radius: 26rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 30rpx rgba(31, 41, 51, 0.05);
}

.warehouse-card--active {
  border-color: #1f6feb;
  background: #f3f8ff;
}

.warehouse-card__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 86rpx;
  height: 86rpx;
  border-radius: 24rpx;
  color: #ffffff;
  background: #1f6feb;
  font-size: 30rpx;
  font-weight: 900;
}

.warehouse-card__body {
  flex: 1;
  min-width: 0;
  margin-left: 18rpx;
}

.warehouse-card__top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.warehouse-card__name {
  flex: 1;
  color: #1f2933;
  font-size: 30rpx;
  font-weight: 900;
  line-height: 1.35;
}

.warehouse-card__distance {
  flex-shrink: 0;
  color: #1f6feb;
  font-size: 24rpx;
  font-weight: 800;
}

.warehouse-card__address {
  display: block;
  margin-top: 10rpx;
  color: #52616f;
  font-size: 24rpx;
  line-height: 1.45;
}

.warehouse-card__meta {
  display: block;
  margin-top: 8rpx;
  color: #98a2ad;
  font-size: 22rpx;
}

.warehouse-card__checked {
  position: absolute;
  right: 20rpx;
  bottom: 18rpx;
  color: #1f6feb;
  font-size: 22rpx;
  font-weight: 800;
}

.empty-card {
  margin-top: 34rpx;
  padding: 70rpx 28rpx;
  border-radius: 26rpx;
  text-align: center;
  background: #ffffff;
}

.empty-card__title {
  display: block;
  color: #1f2933;
  font-size: 30rpx;
  font-weight: 800;
}

.empty-card__desc {
  display: block;
  margin-top: 10rpx;
  color: #7b8794;
  font-size: 24rpx;
}

.load-tip {
  padding: 28rpx 0;
  color: #98a2ad;
  font-size: 24rpx;
  text-align: center;
}
</style>
