<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">出库记录</h1>
      </div>
    </div>

    <section class="page-card record-page-card">
      <div class="record-filter-panel">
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
            <el-form :model="queryForm" class="record-filter-form" label-position="top" @submit.native.prevent>
              <div class="filter-grid">
                <el-form-item label="出库单号">
                  <el-input
                    v-model="queryForm.outboundNo"
                    placeholder="请输入出库单号"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="关联波次">
                  <el-input
                    v-model="queryForm.waveNo"
                    placeholder="请输入关联波次"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="复核结果">
                  <el-select v-model="queryForm.reviewStatus" clearable placeholder="请选择复核结果">
                    <el-option
                      v-for="item in reviewStatusOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="出库状态">
                  <el-select v-model="queryForm.outboundStatus" clearable placeholder="请选择出库状态">
                    <el-option
                      v-for="item in outboundStatusOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="复核人">
                  <el-input
                    v-model="queryForm.reviewerName"
                    placeholder="请输入复核人"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <div class="filter-actions">
                  <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
                  <el-button icon="el-icon-refresh-left" @click="handleReset">重置</el-button>
                  <el-button
                    v-permission="['outbound:record:view']"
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
        <el-table-column prop="outboundNo" label="出库单号" min-width="160" />
        <el-table-column prop="waveNo" label="关联波次" min-width="160" />
        <el-table-column prop="reviewStatusText" label="复核结果" min-width="120" />
        <el-table-column prop="outboundStatusText" label="出库状态" min-width="120" />
        <el-table-column prop="reviewerName" label="复核人" min-width="120" />
        <el-table-column prop="outboundTime" label="出库时间" min-width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button type="text" size="small" @click="handleTrace(scope.row)">追溯</el-button>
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

    <el-dialog title="出库记录详情" :visible.sync="detailVisible" width="620px">
      <el-descriptions :column="2" border v-loading="detailLoading">
        <el-descriptions-item label="出库单号">{{ detail.outboundNo || "-" }}</el-descriptions-item>
        <el-descriptions-item label="关联波次">{{ detail.waveNo || "-" }}</el-descriptions-item>
        <el-descriptions-item label="复核状态">{{ detail.reviewStatusText || "-" }}</el-descriptions-item>
        <el-descriptions-item label="出库状态">{{ detail.outboundStatusText || "-" }}</el-descriptions-item>
        <el-descriptions-item label="复核人">{{ detail.reviewerName || "-" }}</el-descriptions-item>
        <el-descriptions-item label="复核时间">{{ detail.reviewTime || "-" }}</el-descriptions-item>
        <el-descriptions-item label="出库时间">{{ detail.outboundTime || "-" }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || "-" }}</el-descriptions-item>
      </el-descriptions>

      <el-table
        v-if="detail.itemList && detail.itemList.length"
        :data="detail.itemList"
        border
        stripe
        size="mini"
        style="margin-top: 16px"
      >
        <el-table-column prop="orderNo" label="订单号" min-width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="shouldOutQty" label="应出库数量" min-width="110" />
        <el-table-column prop="actualOutQty" label="实出库数量" min-width="110" />
      </el-table>

      <div slot="footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <outbound-trace-dialog
      :visible.sync="traceVisible"
      :loading="traceLoading"
      :trace-data="traceData"
    />
  </div>
</template>

<script>
import { exportOutbounds, getOutboundDetail, getOutboundPage, getOutboundTrace } from "@/api/outbound";
import OutboundTraceDialog from "@/components/OutboundTraceDialog.vue";
import { downloadBlob } from "@/utils/download";

const reviewStatusOptions = [
  { value: "WAIT_REVIEW", label: "待复核" },
  { value: "PASSED", label: "复核通过" },
  { value: "REJECTED", label: "复核驳回" }
];

const outboundStatusOptions = [
  { value: "WAIT_CONFIRM", label: "待确认" },
  { value: "FINISHED", label: "已出库" },
  { value: "CANCELLED", label: "已取消" }
];

const createDefaultQueryForm = () => ({
  current: 1,
  size: 10,
  outboundNo: "",
  waveNo: "",
  outboundStatus: "",
  reviewStatus: "",
  reviewerName: ""
});

export default {
  name: "OutboundRecordPage",
  components: {
    OutboundTraceDialog
  },
  computed: {
    activeFilterCount() {
      return [
        this.queryForm.outboundNo,
        this.queryForm.waveNo,
        this.queryForm.outboundStatus,
        this.queryForm.reviewStatus,
        this.queryForm.reviewerName
      ].filter((item) => String(item || "").trim()).length;
    }
  },
  data() {
    return {
      loading: false,
      exporting: false,
      detailLoading: false,
      traceLoading: false,
      detailVisible: false,
      traceVisible: false,
      filterExpanded: false,
      total: 0,
      reviewStatusOptions,
      outboundStatusOptions,
      queryForm: createDefaultQueryForm(),
      tableData: [],
      detail: {},
      traceData: {}
    };
  },
  created() {
    this.fetchData();
  },
  methods: {
    buildQueryParams(includePage = true) {
      const params = {};
      if (includePage) {
        params.current = this.queryForm.current;
        params.size = this.queryForm.size;
      }
      ["outboundNo", "waveNo", "outboundStatus", "reviewStatus", "reviewerName"].forEach((key) => {
        const value = this.queryForm[key];
        if (String(value || "").trim()) {
          params[key] = String(value).trim();
        }
      });
      return params;
    },
    async fetchData() {
      this.loading = true;
      try {
        const response = await getOutboundPage(this.buildQueryParams());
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
      this.fetchData();
    },
    toggleFilterPanel() {
      this.filterExpanded = !this.filterExpanded;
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
        const blob = await exportOutbounds(this.buildQueryParams(false));
        downloadBlob(blob, `出库记录-${new Date().getTime()}.csv`);
      } finally {
        this.exporting = false;
      }
    },
    async handleView(row) {
      this.detailVisible = true;
      this.detailLoading = true;
      try {
        const response = await getOutboundDetail(row.id);
        this.detail = response.data || {};
      } finally {
        this.detailLoading = false;
      }
    },
    async handleTrace(row) {
      this.traceVisible = true;
      this.traceLoading = true;
      try {
        const response = await getOutboundTrace(row.id);
        this.traceData = response.data || {};
      } finally {
        this.traceLoading = false;
      }
    }
  }
};
</script>

<style scoped>
.record-page-card {
  padding: 20px;
}

.record-filter-panel {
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

.record-filter-form :deep(.el-form-item) {
  margin: 0;
}

.record-filter-form :deep(.el-form-item__label) {
  padding-bottom: 6px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.record-filter-form :deep(.el-input),
.record-filter-form :deep(.el-select) {
  width: 100%;
}

.record-filter-form :deep(.el-input__inner),
.record-filter-form :deep(.el-select .el-input__inner) {
  height: 38px;
  border-color: #d9e5f1;
  border-radius: 10px;
  background-color: #fff;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}

.record-filter-form :deep(.el-input__inner:focus) {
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

@media (max-width: 640px) {
  .record-page-card {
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
