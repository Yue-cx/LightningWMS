<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">出库复核</h1>
      </div>
      <div class="toolbar-actions">
        <el-button v-permission="['outbound:review:create']" type="primary" @click="handleCreate">生成出库单</el-button>
      </div>
    </div>

    <section class="page-card review-page-card">
      <div class="review-filter-panel">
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
            <el-form :model="queryForm" class="review-filter-form" label-position="top" @submit.native.prevent>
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
                <el-form-item label="复核状态">
                  <el-select v-model="queryForm.reviewStatus" clearable placeholder="请选择复核状态">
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
                    v-permission="['outbound:review:view']"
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
        <el-table-column label="复核状态" min-width="120">
          <template slot-scope="scope">
            <el-tag :type="reviewStatusTagMap[scope.row.reviewStatus] || 'info'" effect="plain">
              {{ scope.row.reviewStatusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="出库状态" min-width="120">
          <template slot-scope="scope">
            <el-tag :type="outboundStatusTagMap[scope.row.outboundStatus] || 'info'" effect="plain">
              {{ scope.row.outboundStatusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewerName" label="复核人" min-width="120" />
        <el-table-column prop="reviewTime" label="复核时间" min-width="160" />
        <el-table-column label="操作" width="260" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button
              v-permission="['outbound:review:review']"
              v-if="scope.row.reviewStatus === 'WAIT_REVIEW'"
              type="text"
              size="small"
              @click="handleReview(scope.row, 'PASSED')"
            >
              复核通过
            </el-button>
            <el-button
              v-permission="['outbound:review:review']"
              v-if="scope.row.reviewStatus === 'WAIT_REVIEW'"
              type="text"
              size="small"
              @click="handleReview(scope.row, 'REJECTED')"
            >
              驳回
            </el-button>
            <el-button
              v-permission="['outbound:review:confirm']"
              v-if="scope.row.reviewStatus === 'PASSED' && scope.row.outboundStatus === 'WAIT_CONFIRM'"
              type="text"
              size="small"
              @click="handleConfirm(scope.row)"
            >
              确认出库
            </el-button>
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

    <el-dialog
      title="生成出库单"
      :visible.sync="createVisible"
      width="620px"
      @closed="handleCreateClosed"
    >
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="90px">
        <el-form-item label="出库单号" prop="outboundNo">
          <el-input v-model="createForm.outboundNo" placeholder="请输入出库单号" />
        </el-form-item>
        <el-form-item label="关联波次" prop="waveId">
          <el-select v-model="createForm.waveId" placeholder="请选择波次" style="width: 100%">
            <el-option
              v-for="item in waveOptions"
              :key="item.id"
              :label="item.waveNo"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="handleCreateCancel">取消</el-button>
        <el-button @click="handleCreateFormReset">重置</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleCreateSubmit">保存</el-button>
      </div>
    </el-dialog>

    <el-dialog
      :title="reviewDialogTitle"
      :visible.sync="reviewVisible"
      width="560px"
      @closed="handleReviewClosed"
    >
      <el-form ref="reviewFormRef" :model="reviewForm" :rules="reviewRules" label-width="90px">
        <el-form-item label="出库单号">
          <el-input :value="reviewForm.outboundNo || '-'" disabled />
        </el-form-item>
        <el-form-item
          :label="reviewRemarkLabel"
          prop="remark"
          :required="reviewForm.reviewStatus === 'REJECTED'"
        >
          <el-input
            v-model="reviewForm.remark"
            type="textarea"
            :rows="4"
            maxlength="255"
            show-word-limit
            :placeholder="reviewRemarkPlaceholder"
          />
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="handleReviewCancel">取消</el-button>
        <el-button type="primary" :loading="reviewSubmitLoading" @click="handleReviewSubmit">
          {{ reviewConfirmText }}
        </el-button>
      </div>
    </el-dialog>

    <el-dialog title="出库单详情" :visible.sync="detailVisible" width="620px">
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
import {
  confirmOutbound,
  createOutbound,
  exportOutbounds,
  getOutboundDetail,
  getOutboundTrace,
  getOutboundPage,
  reviewOutbound
} from "@/api/outbound";
import OutboundTraceDialog from "@/components/OutboundTraceDialog.vue";
import { downloadBlob } from "@/utils/download";
import { getWaveOptions } from "@/api/wave";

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

const reviewStatusTagMap = {
  WAIT_REVIEW: "warning",
  PASSED: "success",
  REJECTED: "danger"
};

const outboundStatusTagMap = {
  WAIT_CONFIRM: "",
  FINISHED: "success",
  CANCELLED: "info"
};

const createDefaultForm = () => ({
  outboundNo: "",
  waveId: null,
  remark: ""
});

const createDefaultQueryForm = () => ({
  current: 1,
  size: 10,
  outboundNo: "",
  waveNo: "",
  reviewStatus: "",
  outboundStatus: "",
  reviewerName: ""
});

const createDefaultReviewForm = () => ({
  id: null,
  outboundNo: "",
  reviewStatus: "",
  remark: ""
});

export default {
  name: "OutboundReviewPage",
  components: {
    OutboundTraceDialog
  },
  computed: {
    activeFilterCount() {
      return [
        this.queryForm.outboundNo,
        this.queryForm.waveNo,
        this.queryForm.reviewStatus,
        this.queryForm.outboundStatus,
        this.queryForm.reviewerName
      ].filter((item) => String(item || "").trim()).length;
    },
    reviewDialogTitle() {
      return this.reviewForm.reviewStatus === "PASSED" ? "复核通过" : "驳回出库单";
    },
    reviewRemarkLabel() {
      return this.reviewForm.reviewStatus === "REJECTED" ? "驳回原因" : "复核备注";
    },
    reviewRemarkPlaceholder() {
      return this.reviewForm.reviewStatus === "REJECTED" ? "请输入驳回原因" : "请输入复核备注（选填）";
    },
    reviewConfirmText() {
      return this.reviewForm.reviewStatus === "REJECTED" ? "确认驳回" : "确认通过";
    }
  },
  data() {
    const validateReviewRemark = (rule, value, callback) => {
      const remark = String(value || "").trim();
      if (this.reviewForm.reviewStatus === "REJECTED" && !remark) {
        callback(new Error("请输入驳回原因"));
        return;
      }
      if (remark.length > 255) {
        callback(new Error("复核备注不能超过255个字符"));
        return;
      }
      callback();
    };

    return {
      loading: false,
      exporting: false,
      submitLoading: false,
      reviewSubmitLoading: false,
      detailLoading: false,
      traceLoading: false,
      createVisible: false,
      reviewVisible: false,
      detailVisible: false,
      traceVisible: false,
      filterExpanded: false,
      createDraft: createDefaultForm(),
      total: 0,
      waveOptions: [],
      reviewStatusOptions,
      outboundStatusOptions,
      reviewStatusTagMap,
      outboundStatusTagMap,
      queryForm: createDefaultQueryForm(),
      tableData: [],
      detail: {},
      traceData: {},
      createForm: createDefaultForm(),
      reviewForm: createDefaultReviewForm(),
      createRules: {
        outboundNo: [{ required: true, message: "请输入出库单号", trigger: "blur" }],
        waveId: [{ required: true, message: "请选择关联波次", trigger: "change" }]
      },
      reviewRules: {
        remark: [{ validator: validateReviewRemark, trigger: "blur" }]
      }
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
      ["outboundNo", "waveNo", "reviewStatus", "outboundStatus", "reviewerName"].forEach((key) => {
        const value = this.queryForm[key];
        if (String(value || "").trim()) {
          params[key] = String(value).trim();
        }
      });
      return params;
    },
    async initializePage() {
      await Promise.all([this.fetchData(), this.fetchWaveOptions()]);
    },
    async fetchWaveOptions() {
      const response = await getWaveOptions();
      this.waveOptions = response.data || [];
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
        downloadBlob(blob, `出库复核-${new Date().getTime()}.csv`);
      } finally {
        this.exporting = false;
      }
    },
    handleCreate() {
      this.resetCreateForm(this.createDraft);
      this.createVisible = true;
    },
    async handleCreateSubmit() {
      this.$refs.createFormRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.submitLoading = true;
        try {
          await createOutbound(this.createForm);
          this.$message.success("生成出库单成功");
          this.createDraft = createDefaultForm();
          this.resetCreateForm(createDefaultForm());
          this.createVisible = false;
          this.fetchData();
        } finally {
          this.submitLoading = false;
        }
      });
    },
    handleCreateCancel() {
      this.createVisible = false;
    },
    handleCreateFormReset() {
      this.createDraft = createDefaultForm();
      this.resetCreateForm(createDefaultForm());
    },
    handleCreateClosed() {
      this.createDraft = {
        ...createDefaultForm(),
        ...this.createForm
      };
      if (this.$refs.createFormRef) {
        this.$refs.createFormRef.clearValidate();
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
    },
    async handleReview(row, reviewStatus) {
      this.reviewForm = {
        ...createDefaultReviewForm(),
        id: row.id,
        outboundNo: row.outboundNo || "",
        reviewStatus
      };
      this.reviewVisible = true;
      this.$nextTick(() => {
        if (this.$refs.reviewFormRef) {
          this.$refs.reviewFormRef.clearValidate();
        }
      });
    },
    handleReviewCancel() {
      this.reviewVisible = false;
    },
    handleReviewClosed() {
      this.reviewForm = createDefaultReviewForm();
      if (this.$refs.reviewFormRef) {
        this.$refs.reviewFormRef.clearValidate();
      }
    },
    async handleReviewSubmit() {
      this.$refs.reviewFormRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        const remark = String(this.reviewForm.remark || "").trim();
        const payload = {
          reviewStatus: this.reviewForm.reviewStatus
        };
        if (remark) {
          payload.remark = remark;
        }
        this.reviewSubmitLoading = true;
        try {
          await reviewOutbound(this.reviewForm.id, payload);
          this.$message.success("出库复核完成");
          this.reviewVisible = false;
          this.fetchData();
        } finally {
          this.reviewSubmitLoading = false;
        }
      });
    },
    async handleConfirm(row) {
      try {
        await this.$confirm(`确认完成出库单「${row.outboundNo}」的出库吗？`, "提示", {
          type: "warning"
        });
        await confirmOutbound(row.id);
        this.$message.success("出库确认完成");
        this.fetchData();
      } catch (error) {
        // User cancelled.
      }
    },
    resetCreateForm(formData = createDefaultForm()) {
      this.createForm = {
        ...createDefaultForm(),
        ...formData
      };
      this.$nextTick(() => {
        if (this.$refs.createFormRef) {
          this.$refs.createFormRef.clearValidate();
        }
      });
    }
  }
};
</script>

<style scoped>
.review-page-card {
  padding: 20px;
}

.review-filter-panel {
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

.review-filter-form :deep(.el-form-item) {
  margin: 0;
}

.review-filter-form :deep(.el-form-item__label) {
  padding-bottom: 6px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.review-filter-form :deep(.el-input),
.review-filter-form :deep(.el-select) {
  width: 100%;
}

.review-filter-form :deep(.el-input__inner),
.review-filter-form :deep(.el-select .el-input__inner) {
  height: 38px;
  border-color: #d9e5f1;
  border-radius: 10px;
  background-color: #fff;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}

.review-filter-form :deep(.el-input__inner:focus) {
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
  .review-page-card {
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
