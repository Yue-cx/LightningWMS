<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">波次管理</h1>
      </div>
    </div>

    <section class="page-card wave-page-card">
      <div class="wave-filter-panel">
        <div class="filter-toolbar">
          <button
            class="filter-toggle-button"
            :class="{ 'is-expanded': filterExpanded }"
            type="button"
            @click="toggleFilterPanel"
          >
            <span class="filter-toggle-button__icon">
              <i class="el-icon-search"></i>
            </span>
            <span class="filter-toggle-button__text">查询</span>
            <el-tag v-if="activeFilterCount > 0" size="mini" type="warning" effect="plain">
              已设置 {{ activeFilterCount }} 项
            </el-tag>
            <i
              class="filter-toggle-button__arrow"
              :class="filterExpanded ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"
            ></i>
          </button>
        </div>

        <el-collapse-transition>
          <div v-show="filterExpanded" class="filter-body">
            <el-form :model="queryForm" class="wave-filter-form" label-position="top" @submit.native.prevent>
              <div class="filter-grid">
                <el-form-item label="波次号">
                  <el-input
                    v-model="queryForm.waveNo"
                    placeholder="请输入波次号"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="仓库">
                  <el-select
                    v-model="queryForm.warehouseId"
                    placeholder="请选择仓库"
                    clearable
                    @change="handleWarehouseChange"
                  >
                    <el-option
                      v-for="item in warehouseOptions"
                      :key="item.id"
                      :label="item.warehouseName"
                      :value="item.id"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="分区">
                  <el-select
                    v-model="queryForm.areaId"
                    placeholder="请选择分区"
                    clearable
                    :disabled="!queryForm.warehouseId"
                  >
                    <el-option
                      v-for="item in areaOptions"
                      :key="item.id"
                      :label="item.areaName"
                      :value="item.id"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="波次状态">
                  <el-select v-model="queryForm.status" placeholder="请选择波次状态" clearable>
                    <el-option
                      v-for="item in waveStatusOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="生成方式">
                  <el-select v-model="queryForm.generateMode" placeholder="请选择生成方式" clearable>
                    <el-option
                      v-for="item in generateModeOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
                <div class="filter-actions">
                  <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
                  <el-button icon="el-icon-refresh-left" @click="handleReset">重置</el-button>
                  <el-button
                    v-permission="['order:wave:view']"
                    type="success"
                    icon="el-icon-download"
                    :loading="exporting"
                    @click="handleExport"
                  >
                    导出
                  </el-button>
                </div>
              </div>
            </el-form>
          </div>
        </el-collapse-transition>
      </div>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="waveNo" label="波次号" min-width="180" />
        <el-table-column prop="warehouseName" label="仓库" min-width="160" />
        <el-table-column prop="areaName" label="分区" min-width="140" />
        <el-table-column prop="windowLabel" label="检测时间窗" min-width="180" />
        <el-table-column label="生成方式" min-width="120">
          <template slot-scope="scope">
            <el-tag :type="scope.row.generateMode === 'AUTO' ? 'success' : 'info'" effect="plain">
              {{ scope.row.generateMode === "AUTO" ? "自动生成" : "手工创建" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderCount" label="订单数" min-width="100" />
        <el-table-column prop="skuCount" label="SKU数" min-width="100" />
        <el-table-column label="状态" min-width="120">
          <template slot-scope="scope">
            <el-tag :type="waveStatusTagMap[scope.row.status] || 'info'" effect="plain">
              {{ scope.row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template slot-scope="scope">
            <el-button
              v-permission="['order:wave:view']"
              type="text"
              size="small"
              @click="handleView(scope.row)"
            >
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :current-page="queryForm.current"
          :page-size="queryForm.size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          @current-change="handleCurrentChange"
          @size-change="handleSizeChange"
        />
      </div>
    </section>

    <el-dialog
      title="波次详情"
      :visible.sync="detailDialogVisible"
      width="860px"
      top="6vh"
    >
      <div v-loading="detailLoading" class="wave-detail-shell">
        <template v-if="detailData">
          <section class="wave-hero">
            <div class="wave-hero-main">
              <div class="wave-eyebrow">Wave Control</div>
              <h2 class="wave-no">{{ detailData.waveNo }}</h2>
              <div class="wave-meta">
                <span>仓库：{{ detailData.warehouseName || "-" }}</span>
                <span>分区：{{ detailData.areaName || "-" }}</span>
              </div>
            </div>
            <div class="wave-status-block">
              <el-tag :type="waveStatusTagMap[detailData.status] || 'info'" effect="dark" size="medium">
                {{ detailData.statusText || detailData.status }}
              </el-tag>
              <div class="wave-status-tip">当前波次由系统自动生成，并按状态推进拣货与出库流程。</div>
            </div>
          </section>

          <section class="wave-metrics">
            <article class="wave-metric-card">
              <span class="wave-metric-label">检测时间窗</span>
              <strong class="wave-metric-value wave-metric-text">
                {{ formatWindowLabel(detailData.windowStart, detailData.windowEnd) }}
              </strong>
            </article>
            <article class="wave-metric-card">
              <span class="wave-metric-label">订单数</span>
              <strong class="wave-metric-value">{{ detailData.orderCount || 0 }}</strong>
            </article>
            <article class="wave-metric-card">
              <span class="wave-metric-label">SKU数</span>
              <strong class="wave-metric-value">{{ detailData.skuCount || 0 }}</strong>
            </article>
          </section>

          <section class="wave-grid">
            <article class="wave-panel">
              <div class="wave-panel-title">生成信息</div>
              <div class="wave-field-list">
                <div class="wave-field">
                  <span class="wave-field-label">生成方式</span>
                  <span class="wave-field-value">{{ detailData.generateMode === "AUTO" ? "自动生成" : "手工创建" }}</span>
                </div>
                <div class="wave-field">
                  <span class="wave-field-label">波次规则</span>
                  <span class="wave-field-value">{{ detailData.waveRule || "-" }}</span>
                </div>
                <div class="wave-field">
                  <span class="wave-field-label">下发时间</span>
                  <span class="wave-field-value">{{ formatDateTime(detailData.releaseTime) }}</span>
                </div>
              </div>
            </article>

            <article class="wave-panel">
              <div class="wave-panel-title">备注</div>
              <div class="wave-remark">
                {{ detailData.remark || "暂无备注信息" }}
              </div>
            </article>
          </section>

          <section class="wave-panel wave-panel-table">
            <div class="wave-panel-title">波次商品明细</div>
            <el-table :data="detailData.itemList || []" border stripe size="mini">
              <el-table-column prop="skuCode" label="商品编码" min-width="130" />
              <el-table-column prop="productName" label="商品名称" min-width="180" />
              <el-table-column prop="spec" label="规格" min-width="140" show-overflow-tooltip />
              <el-table-column prop="unit" label="单位" min-width="90" />
              <el-table-column prop="relatedOrderCount" label="关联订单数" min-width="110" />
              <el-table-column label="总下单数量" min-width="120">
                <template slot-scope="scope">
                  {{ formatQuantity(scope.row.totalOrderQty) }}
                </template>
              </el-table-column>
              <el-table-column label="已拣数量" min-width="110">
                <template slot-scope="scope">
                  {{ formatQuantity(scope.row.totalPickedQty) }}
                </template>
              </el-table-column>
              <el-table-column label="已出库数量" min-width="120">
                <template slot-scope="scope">
                  {{ formatQuantity(scope.row.totalShippedQty) }}
                </template>
              </el-table-column>
            </el-table>
          </section>
        </template>
      </div>

      <div slot="footer">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getAreaOptions } from "@/api/inventory";
import { downloadBlob } from "@/utils/download";
import { exportWaves, getWaveDetail, getWavePage, getWaveWarehouseOptions } from "@/api/wave";

const waveStatusOptions = [
  { value: "GENERATED", label: "已生成" },
  { value: "RELEASED", label: "已下发" },
  { value: "PICKING", label: "拣货中" },
  { value: "FINISHED", label: "已完成" },
  { value: "CANCELLED", label: "已取消" }
];

const generateModeOptions = [
  { value: "AUTO", label: "自动生成" },
  { value: "MANUAL", label: "手工创建" }
];

const waveStatusTagMap = {
  GENERATED: "info",
  RELEASED: "",
  PICKING: "warning",
  FINISHED: "success",
  CANCELLED: "info"
};

const createDefaultQueryForm = () => ({
  current: 1,
  size: 10,
  waveNo: "",
  warehouseId: null,
  areaId: null,
  status: "",
  generateMode: ""
});

export default {
  name: "OrderWavePage",
  data() {
    return {
      loading: false,
      exporting: false,
      detailLoading: false,
      detailDialogVisible: false,
      detailData: null,
      filterExpanded: false,
      total: 0,
      warehouseOptions: [],
      areaOptions: [],
      waveStatusOptions,
      generateModeOptions,
      waveStatusTagMap,
      queryForm: createDefaultQueryForm(),
      tableData: []
    };
  },
  created() {
    this.initializePage();
  },
  methods: {
    buildQueryParams(includePage = true) {
      const params = {};
      if (includePage) {
        params.current = this.queryForm.current;
        params.size = this.queryForm.size;
      }
      if (String(this.queryForm.waveNo || "").trim()) {
        params.waveNo = String(this.queryForm.waveNo).trim();
      }
      if (this.queryForm.warehouseId) {
        params.warehouseId = this.queryForm.warehouseId;
      }
      if (this.queryForm.areaId) {
        params.areaId = this.queryForm.areaId;
      }
      if (String(this.queryForm.status || "").trim()) {
        params.status = this.queryForm.status;
      }
      if (String(this.queryForm.generateMode || "").trim()) {
        params.generateMode = this.queryForm.generateMode;
      }
      return params;
    },
    async initializePage() {
      await Promise.all([this.fetchData(), this.fetchWarehouseOptions()]);
    },
    async fetchWarehouseOptions() {
      const response = await getWaveWarehouseOptions();
      this.warehouseOptions = response.data || [];
    },
    async fetchAreaOptions(warehouseId) {
      if (!warehouseId) {
        this.areaOptions = [];
        return;
      }
      const response = await getAreaOptions({ warehouseId });
      this.areaOptions = response.data || [];
    },
    async fetchData() {
      this.loading = true;
      try {
        const response = await getWavePage(this.buildQueryParams());
        const pageData = response.data || {};
        this.tableData = pageData.records || [];
        this.total = pageData.total || 0;
      } finally {
        this.loading = false;
      }
    },
    handleSearch() {
      this.queryForm.current = 1;
      this.fetchData();
    },
    handleReset() {
      this.queryForm = createDefaultQueryForm();
      this.areaOptions = [];
      this.fetchData();
    },
    toggleFilterPanel() {
      this.filterExpanded = !this.filterExpanded;
    },
    async handleWarehouseChange(warehouseId) {
      this.queryForm.areaId = null;
      await this.fetchAreaOptions(warehouseId);
    },
    handleCurrentChange(current) {
      this.queryForm.current = current;
      this.fetchData();
    },
    handleSizeChange(size) {
      this.queryForm.size = size;
      this.queryForm.current = 1;
      this.fetchData();
    },
    async handleExport() {
      this.exporting = true;
      try {
        const blob = await exportWaves(this.buildQueryParams(false));
        downloadBlob(blob, `波次管理-${new Date().getTime()}.csv`);
      } finally {
        this.exporting = false;
      }
    },
    async handleView(row) {
      this.detailDialogVisible = true;
      this.detailLoading = true;
      try {
        const response = await getWaveDetail(row.id);
        this.detailData = response.data || null;
      } finally {
        this.detailLoading = false;
      }
    },
    formatWindowLabel(windowStart, windowEnd) {
      if (!windowStart || !windowEnd) {
        return "手工波次";
      }
      return `${this.formatDateTime(windowStart, false)} - ${this.formatTime(windowEnd)}`;
    },
    formatDateTime(value, withDate = true) {
      if (!value) {
        return "-";
      }
      const normalized = typeof value === "string" ? value.replace(" ", "T") : value;
      const date = new Date(normalized);
      if (Number.isNaN(date.getTime())) {
        return value;
      }
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const day = String(date.getDate()).padStart(2, "0");
      const hours = String(date.getHours()).padStart(2, "0");
      const minutes = String(date.getMinutes()).padStart(2, "0");
      if (!withDate) {
        return `${month}-${day} ${hours}:${minutes}`;
      }
      return `${date.getFullYear()}-${month}-${day} ${hours}:${minutes}`;
    },
    formatTime(value) {
      if (!value) {
        return "-";
      }
      const normalized = typeof value === "string" ? value.replace(" ", "T") : value;
      const date = new Date(normalized);
      if (Number.isNaN(date.getTime())) {
        return value;
      }
      const hours = String(date.getHours()).padStart(2, "0");
      const minutes = String(date.getMinutes()).padStart(2, "0");
      return `${hours}:${minutes}`;
    },
    formatQuantity(value) {
      return Number(value || 0).toFixed(3).replace(/\.?0+$/, "");
    }
  },
  computed: {
    activeFilterCount() {
      return [
        this.queryForm.waveNo,
        this.queryForm.warehouseId,
        this.queryForm.areaId,
        this.queryForm.status,
        this.queryForm.generateMode
      ].filter((item) => String(item || "").trim()).length;
    }
  }
};
</script>

<style scoped>
.wave-page-card {
  padding: 20px;
}

.wave-filter-panel {
  margin-bottom: 18px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}

.filter-toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-toggle-button {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 38px;
  padding: 0 14px 0 10px;
  border: 1px solid #d9e5f1;
  border-radius: 10px;
  background: #fff;
  color: #1f2d3d;
  cursor: pointer;
  font-size: 14px;
  font-weight: 700;
  transition: border-color 0.18s ease, box-shadow 0.18s ease, color 0.18s ease;
}

.filter-toggle-button:hover,
.filter-toggle-button.is-expanded {
  border-color: #3b82f6;
  color: #2563eb;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.filter-toggle-button__icon {
  display: grid;
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  place-items: center;
  border-radius: 8px;
  background: rgba(59, 130, 246, 0.1);
  color: #2563eb;
  font-size: 14px;
}

.filter-toggle-button__text {
  white-space: nowrap;
}

.filter-toggle-button__arrow {
  color: #8b9bb1;
  font-size: 13px;
  transition: transform 0.18s ease, color 0.18s ease;
}

.filter-toggle-button.is-expanded .filter-toggle-button__arrow {
  color: #2563eb;
}

.filter-body {
  padding-top: 16px;
}

.filter-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(180px, 1fr));
  gap: 14px 16px;
  align-items: end;
}

.wave-filter-form :deep(.el-form-item) {
  margin: 0;
}

.wave-filter-form :deep(.el-form-item__label) {
  padding-bottom: 6px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.wave-filter-form :deep(.el-input),
.wave-filter-form :deep(.el-select) {
  width: 100%;
}

.wave-filter-form :deep(.el-input__inner),
.wave-filter-form :deep(.el-select .el-input__inner) {
  height: 38px;
  border-color: #d9e5f1;
  border-radius: 10px;
  background-color: #fff;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}

.wave-filter-form :deep(.el-input__inner:focus) {
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.12);
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 38px;
}

.filter-actions .el-button {
  min-width: 86px;
  border-radius: 10px;
}

.filter-actions .el-button + .el-button {
  margin-left: 0;
}

.wave-detail-shell {
  min-height: 260px;
}

.wave-hero {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 18px;
  padding: 22px 24px;
  border-radius: 22px;
  background:
    linear-gradient(135deg, rgba(12, 30, 48, 0.98), rgba(15, 58, 86, 0.92)),
    radial-gradient(circle at top right, rgba(104, 210, 255, 0.2), transparent 42%);
  color: #eef8ff;
}

.wave-eyebrow {
  font-size: 11px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: rgba(172, 224, 255, 0.88);
}

.wave-no {
  margin: 10px 0 8px;
  font-size: 28px;
  line-height: 1.1;
  color: #ffffff;
}

.wave-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 18px;
  font-size: 13px;
  color: rgba(230, 243, 252, 0.82);
}

.wave-status-block {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
  max-width: 240px;
}

.wave-status-tip {
  font-size: 12px;
  line-height: 1.6;
  text-align: right;
  color: rgba(226, 240, 250, 0.76);
}

.wave-metrics {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 18px;
}

.wave-metric-card,
.wave-panel {
  border-radius: 20px;
  background: linear-gradient(180deg, #ffffff, #f7fafc);
  box-shadow:
    inset 0 0 0 1px rgba(17, 40, 60, 0.06),
    0 14px 32px rgba(17, 40, 60, 0.08);
}

.wave-metric-card {
  padding: 18px 20px;
}

.wave-metric-label {
  display: block;
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #6a7e91;
}

.wave-metric-value {
  display: block;
  margin-top: 10px;
  font-size: 28px;
  line-height: 1.2;
  color: #17324f;
}

.wave-metric-text {
  font-size: 18px;
}

.wave-grid {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 14px;
  margin-top: 18px;
}

.wave-panel {
  padding: 18px 20px;
}

.wave-panel-table {
  margin-top: 18px;
}

.wave-panel-title {
  margin-bottom: 14px;
  font-size: 14px;
  font-weight: 700;
  color: #17324f;
}

.wave-field-list {
  display: grid;
  gap: 14px;
}

.wave-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.wave-field-label {
  font-size: 12px;
  color: #6f8397;
}

.wave-field-value,
.wave-remark {
  color: #16324f;
  font-size: 14px;
  line-height: 1.7;
  word-break: break-word;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

@media (max-width: 1280px) {
  .filter-grid {
    grid-template-columns: repeat(3, minmax(180px, 1fr));
  }
}

@media (max-width: 960px) {
  .filter-grid {
    grid-template-columns: repeat(2, minmax(160px, 1fr));
  }
}

@media (max-width: 900px) {
  .wave-hero,
  .wave-grid {
    grid-template-columns: 1fr;
    display: grid;
  }

  .wave-status-block {
    align-items: flex-start;
    max-width: none;
  }

  .wave-status-tip {
    text-align: left;
  }

  .wave-metrics {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .wave-page-card {
    padding: 14px;
  }

  .filter-toolbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .filter-toggle-button {
    width: 100%;
    justify-content: center;
  }

  .filter-grid {
    grid-template-columns: 1fr;
  }

  .filter-actions {
    justify-content: flex-start;
  }
}
</style>
