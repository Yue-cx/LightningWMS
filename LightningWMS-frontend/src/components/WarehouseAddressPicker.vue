<template>
  <el-dialog
    :visible.sync="innerVisible"
    append-to-body
    width="960px"
    top="6vh"
    custom-class="warehouse-map-dialog"
    @open="handleOpen"
  >
    <div slot="title" class="dialog-title">
      <span class="dialog-title-main">地图选址</span>
      <span class="dialog-title-sub">点击地图确认位置，系统会自动回填详细地址。</span>
    </div>

    <div class="map-picker-shell">
      <aside class="map-sidebar">
        <div class="map-sidebar-eyebrow">Address Console</div>
        <div class="map-sidebar-title">地址定位</div>
        <div class="map-sidebar-desc">
          先搜索大致区域，再点击地图精确选点。确认后会把当前地址同步写回表单。
        </div>

        <div class="map-search">
          <el-input
            v-model="searchKeyword"
            clearable
            placeholder="搜索园区、街道或地标"
            @keyup.enter.native="handleSearch"
          >
            <el-button
              slot="append"
              icon="el-icon-search"
              :loading="searchLoading"
              @click="handleSearch"
            />
          </el-input>
        </div>

        <div class="map-search-results">
          <div class="panel-label">搜索结果</div>
          <div v-if="searchResults.length" class="result-list">
            <button
              v-for="(item, index) in searchResults"
              :key="item.id || `${item.name}-${index}`"
              type="button"
              class="result-item"
              @click="focusResult(item)"
            >
              <span class="result-item-title">{{ formatPoiTitle(item) }}</span>
              <span class="result-item-meta">{{ formatPoiAddress(item) || "点击后定位到该地址" }}</span>
            </button>
          </div>
          <div v-else class="empty-state">
            请输入关键词，或直接点击地图选址。
          </div>
        </div>

        <div class="selected-panel">
          <div class="panel-label">当前选中</div>
          <div class="selected-status">
            <span>{{ reverseLoading ? "正在解析地址..." : "地址状态" }}</span>
            <span>{{ selectedAddress ? "Ready" : "Waiting" }}</span>
          </div>
          <div class="selected-address">
            {{ selectedAddress || "尚未选择地址，点击右侧地图即可生成地址。" }}
          </div>
          <div v-if="selectedLat !== null && selectedLng !== null" class="selected-coord">
            {{ selectedLat.toFixed(6) }}, {{ selectedLng.toFixed(6) }}
          </div>
        </div>
      </aside>

      <section class="map-stage">
        <div class="map-stage-badge">高德地图 / 点击地图完成选址</div>
        <div ref="mapRef" class="map-canvas" />
      </section>
    </div>

    <div slot="footer" class="dialog-footer">
      <el-button @click="innerVisible = false">取消</el-button>
      <el-button type="primary" :disabled="!selectedAddress" @click="handleConfirm">确认地址</el-button>
    </div>
  </el-dialog>
</template>

<script>
const DEFAULT_CENTER = [114.0579, 22.5431];
const AMAP_SCRIPT_ID = "amap-js-api";
const AMAP_WEB_KEY = process.env.VUE_APP_AMAP_WEB_KEY || "";
const AMAP_SECURITY_CODE = process.env.VUE_APP_AMAP_SECURITY_CODE || "";
const AMAP_PLUGINS = [
  "AMap.Geocoder",
  "AMap.PlaceSearch",
  "AMap.ToolBar",
  "AMap.Scale"
];

let amapLoader = null;

function loadAmapAssets() {
  if (window.AMap) {
    return Promise.resolve(window.AMap);
  }
  if (!AMAP_WEB_KEY || !AMAP_SECURITY_CODE) {
    return Promise.reject(new Error("请先配置高德地图 Key 和安全密钥"));
  }
  if (amapLoader) {
    return amapLoader;
  }

  window._AMapSecurityConfig = {
    securityJsCode: AMAP_SECURITY_CODE
  };

  amapLoader = new Promise((resolve, reject) => {
    const callbackName = `onAmapLoaded_${Date.now()}`;
    const cleanup = () => {
      delete window[callbackName];
    };
    window[callbackName] = () => {
      if (window.AMap) {
        cleanup();
        resolve(window.AMap);
      } else {
        cleanup();
        reject(new Error("高德地图资源加载失败"));
      }
    };

    const existingScript = document.getElementById(AMAP_SCRIPT_ID);
    if (existingScript) {
      existingScript.addEventListener("load", () => window[callbackName](), { once: true });
      existingScript.addEventListener("error", () => {
        cleanup();
        reject(new Error("高德地图资源加载失败"));
      }, { once: true });
      return;
    }

    const script = document.createElement("script");
    script.id = AMAP_SCRIPT_ID;
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${encodeURIComponent(AMAP_WEB_KEY)}&plugin=${AMAP_PLUGINS.join(",")}&callback=${callbackName}`;
    script.async = true;
    script.onerror = () => {
      cleanup();
      reject(new Error("高德地图资源加载失败"));
    };
    document.body.appendChild(script);
  });
  return amapLoader;
}

function escapeHtml(value) {
  return String(value || "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

export default {
  name: "WarehouseAddressPicker",
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    initialAddress: {
      type: String,
      default: ""
    }
  },
  data() {
    return {
      innerVisible: false,
      AMap: null,
      map: null,
      marker: null,
      geocoder: null,
      placeSearch: null,
      infoWindow: null,
      mapControlsAdded: false,
      searchKeyword: "",
      searchLoading: false,
      reverseLoading: false,
      searchResults: [],
      selectedAddress: "",
      selectedLat: null,
      selectedLng: null
    };
  },
  watch: {
    visible: {
      immediate: true,
      handler(value) {
        this.innerVisible = value;
      }
    },
    innerVisible(value) {
      this.$emit("update:visible", value);
    },
    initialAddress: {
      immediate: true,
      handler(value) {
        if (!this.innerVisible) {
          this.selectedAddress = value || "";
        }
        this.searchKeyword = value || "";
      }
    }
  },
  beforeDestroy() {
    if (this.map) {
      this.map.destroy();
      this.map = null;
      this.marker = null;
      this.infoWindow = null;
    }
  },
  methods: {
    async handleOpen() {
      try {
        this.AMap = await loadAmapAssets();
        await this.$nextTick();
        this.initMap();
        await this.ensureMapServices();
        this.searchKeyword = this.initialAddress || "";
        this.searchResults = [];
        this.selectedAddress = this.initialAddress || "";
      } catch (error) {
        this.$message.error(error.message || "地图服务加载失败，请稍后重试");
        this.innerVisible = false;
      }
    },
    initMap() {
      if (!this.$refs.mapRef || !this.AMap) {
        return;
      }
      if (!this.map) {
        this.map = new this.AMap.Map(this.$refs.mapRef, {
          zoom: 12,
          center: DEFAULT_CENTER,
          resizeEnable: true,
          viewMode: "2D",
          mapStyle: "amap://styles/normal"
        });
        this.map.on("click", this.handleMapClick);
      }
      this.$nextTick(() => {
        this.map.resize();
      });
    },
    ensureMapServices() {
      if (this.geocoder && this.placeSearch) {
        return Promise.resolve();
      }
      if (!this.AMap) {
        return Promise.reject(new Error("高德地图尚未加载完成"));
      }
      return new Promise((resolve) => {
        this.AMap.plugin(AMAP_PLUGINS, () => {
          if (!this.geocoder) {
            this.geocoder = new this.AMap.Geocoder({
              city: "全国",
              radius: 1000,
              extensions: "all"
            });
          }
          if (!this.placeSearch) {
            this.placeSearch = new this.AMap.PlaceSearch({
              city: "全国",
              pageSize: 6,
              pageIndex: 1,
              extensions: "all"
            });
          }
          if (this.map && !this.mapControlsAdded) {
            this.map.addControl(new this.AMap.ToolBar());
            this.map.addControl(new this.AMap.Scale());
            this.mapControlsAdded = true;
          }
          resolve();
        });
      });
    },
    async handleSearch() {
      const keyword = (this.searchKeyword || "").trim();
      if (!keyword) {
        this.searchResults = [];
        return;
      }
      this.searchLoading = true;
      try {
        await this.ensureMapServices();
        this.searchResults = await this.searchPois(keyword);
        if (!this.searchResults.length) {
          this.$message.warning("未搜索到匹配地址，请换个关键词试试");
        }
      } catch (error) {
        this.$message.error(error.message || "地址搜索失败，请检查高德地图配置后重试");
      } finally {
        this.searchLoading = false;
      }
    },
    searchPois(keyword) {
      return new Promise((resolve, reject) => {
        this.placeSearch.search(keyword, (status, result) => {
          if (status === "complete" && result.poiList && Array.isArray(result.poiList.pois)) {
            resolve(result.poiList.pois);
            return;
          }
          if (status === "no_data") {
            resolve([]);
            return;
          }
          reject(new Error(result && result.info ? `地址搜索失败：${result.info}` : "地址搜索失败"));
        });
      });
    },
    focusResult(item) {
      const location = this.normalizeAmapLocation(item.location);
      if (!location || !this.map) {
        return;
      }
      if (Number.isNaN(location.lng) || Number.isNaN(location.lat)) {
        this.$message.warning("该搜索结果缺少有效坐标，请选择其他地址");
        return;
      }
      this.map.setZoomAndCenter(17, [location.lng, location.lat]);
      const address = this.buildPoiAddress(item);
      this.placeMarker(location.lng, location.lat, address);
      this.selectedAddress = address;
      this.searchKeyword = address;
    },
    async handleMapClick(event) {
      const lng = event.lnglat.getLng();
      const lat = event.lnglat.getLat();
      this.placeMarker(lng, lat, "正在解析地址...");
      await this.reverseGeocode(lng, lat);
    },
    placeMarker(lng, lat, popupText) {
      if (!this.map || !this.AMap) {
        return;
      }
      if (!this.marker) {
        this.marker = new this.AMap.Marker({
          position: [lng, lat],
          map: this.map,
          anchor: "bottom-center"
        });
      } else {
        this.marker.setPosition([lng, lat]);
      }
      this.selectedLat = lat;
      this.selectedLng = lng;
      if (popupText) {
        this.openInfoWindow(lng, lat, popupText);
      }
    },
    openInfoWindow(lng, lat, content) {
      if (!this.infoWindow) {
        this.infoWindow = new this.AMap.InfoWindow({
          offset: new this.AMap.Pixel(0, -34),
          closeWhenClickMap: true
        });
      }
      this.infoWindow.setContent(`<div class="amap-address-window">${escapeHtml(content)}</div>`);
      this.infoWindow.open(this.map, [lng, lat]);
    },
    async reverseGeocode(lng, lat) {
      this.reverseLoading = true;
      try {
        await this.ensureMapServices();
        this.selectedAddress = await this.getAddressByLocation(lng, lat);
        this.searchKeyword = this.selectedAddress;
        if (this.selectedAddress) {
          this.openInfoWindow(lng, lat, this.selectedAddress);
        }
      } catch (error) {
        this.$message.error(error.message || "地图地址解析失败，请重新选择");
      } finally {
        this.reverseLoading = false;
      }
    },
    getAddressByLocation(lng, lat) {
      return new Promise((resolve, reject) => {
        this.geocoder.getAddress([lng, lat], (status, result) => {
          if (status === "complete" && result.regeocode) {
            const address = result.regeocode.formattedAddress || "";
            if (address) {
              resolve(address);
              return;
            }
          }
          reject(new Error(result && result.info ? `地图地址解析失败：${result.info}` : "地图地址解析失败，请重新选择"));
        });
      });
    },
    normalizeAmapLocation(location) {
      if (!location) {
        return null;
      }
      if (Array.isArray(location) && location.length >= 2) {
        return {
          lng: Number(location[0]),
          lat: Number(location[1])
        };
      }
      if (typeof location.getLng === "function" && typeof location.getLat === "function") {
        return {
          lng: Number(location.getLng()),
          lat: Number(location.getLat())
        };
      }
      if (typeof location.lng !== "undefined" && typeof location.lat !== "undefined") {
        return {
          lng: Number(location.lng),
          lat: Number(location.lat)
        };
      }
      return null;
    },
    buildPoiAddress(item) {
      const parts = [item.pname, item.cityname, item.adname, item.address, item.name]
        .filter((value) => value && typeof value === "string" && value !== "[]");
      return Array.from(new Set(parts)).join("") || item.name || "";
    },
    formatPoiTitle(item) {
      return item.name || "未命名地点";
    },
    formatPoiAddress(item) {
      return this.buildPoiAddress(item);
    },
    handleConfirm() {
      if (!this.selectedAddress) {
        this.$message.warning("请先在地图上选择地址");
        return;
      }
      this.$emit("selected", {
        address: this.selectedAddress,
        lat: this.selectedLat,
        lng: this.selectedLng
      });
      this.innerVisible = false;
    }
  }
};
</script>

<style scoped>
.dialog-title {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.dialog-title-main {
  color: #16324f;
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.dialog-title-sub {
  color: #6b7e8f;
  font-size: 12px;
}

.map-picker-shell {
  display: grid;
  grid-template-columns: 310px 1fr;
  gap: 18px;
  min-height: 560px;
}

.map-sidebar {
  padding: 18px;
  border-radius: 24px;
  background:
    linear-gradient(180deg, rgba(12, 27, 43, 0.96), rgba(21, 47, 71, 0.94)),
    radial-gradient(circle at top, rgba(98, 182, 255, 0.18), transparent 46%);
  color: #f4f7fb;
  box-shadow: inset 0 0 0 1px rgba(138, 196, 255, 0.14);
}

.map-sidebar-eyebrow {
  font-size: 11px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: rgba(170, 217, 255, 0.88);
}

.map-sidebar-title {
  margin-top: 10px;
  font-size: 26px;
  font-weight: 700;
  line-height: 1.15;
}

.map-sidebar-desc {
  margin-top: 10px;
  color: rgba(227, 238, 249, 0.76);
  font-size: 13px;
  line-height: 1.6;
}

.map-search {
  margin-top: 18px;
}

.map-search-results,
.selected-panel {
  margin-top: 18px;
  padding: 14px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.06);
  box-shadow: inset 0 0 0 1px rgba(181, 214, 255, 0.12);
}

.panel-label {
  margin-bottom: 12px;
  font-size: 11px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: rgba(178, 220, 255, 0.78);
}

.result-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 220px;
  overflow-y: auto;
}

.result-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.07);
  color: #f4f7fb;
  text-align: left;
  cursor: pointer;
  transition: transform 0.2s ease, background 0.2s ease;
}

.result-item:hover {
  transform: translateY(-1px);
  background: rgba(255, 255, 255, 0.12);
}

.result-item-title {
  font-size: 13px;
  line-height: 1.5;
}

.result-item-meta,
.empty-state,
.selected-coord {
  color: rgba(222, 235, 247, 0.7);
  font-size: 12px;
}

.selected-status {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 12px;
  color: rgba(214, 233, 248, 0.82);
}

.selected-address {
  min-height: 68px;
  color: #ffffff;
  font-size: 13px;
  line-height: 1.7;
}

.map-stage {
  position: relative;
  border-radius: 28px;
  overflow: hidden;
  background:
    linear-gradient(145deg, rgba(13, 27, 45, 0.86), rgba(228, 237, 246, 0.82)),
    linear-gradient(180deg, #dce8f1, #f4f7fb);
  box-shadow:
    inset 0 0 0 1px rgba(29, 65, 92, 0.08),
    0 24px 54px rgba(17, 41, 63, 0.12);
}

.map-stage-badge {
  position: absolute;
  top: 16px;
  left: 16px;
  z-index: 500;
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(8, 24, 40, 0.74);
  color: #eff7ff;
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  box-shadow: 0 10px 30px rgba(7, 21, 35, 0.2);
}

.map-canvas {
  width: 100%;
  min-height: 560px;
}

@media (max-width: 960px) {
  .map-picker-shell {
    grid-template-columns: 1fr;
  }

  .map-canvas {
    min-height: 420px;
  }
}
</style>
