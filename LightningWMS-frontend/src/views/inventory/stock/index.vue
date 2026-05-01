<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">库存总览</h1>
      </div>
      <div class="toolbar-actions">
        <el-button type="primary" @click="recordVisible = true; fetchRecordData()">库存流水</el-button>
      </div>
    </div>

    <section class="page-card stock-page-card">
      <div class="stock-filter-panel">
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
            <el-form :model="queryForm" class="stock-filter-form" label-position="top" @submit.native.prevent>
              <div class="filter-grid">
                <el-form-item label="SKU编码">
                  <el-input
                    v-model="queryForm.skuCode"
                    placeholder="请输入SKU编码"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="商品名称">
                  <el-input
                    v-model="queryForm.productName"
                    placeholder="请输入商品名称"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="预警状态">
                  <el-select v-model="queryForm.warningStatus" placeholder="请选择预警状态" clearable>
                    <el-option label="正常" value="NORMAL" />
                    <el-option label="低库存" value="LOW" />
                    <el-option label="缺货" value="OUT" />
                  </el-select>
                </el-form-item>
                <div class="filter-actions">
                  <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
                  <el-button icon="el-icon-refresh-left" @click="handleReset">重置</el-button>
                  <el-button
                    v-permission="['inventory:stock:view']"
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
        <el-table-column prop="skuCode" label="SKU编码" min-width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="180" />
        <el-table-column prop="unit" label="单位" min-width="80" />
        <el-table-column prop="locationCount" label="库位数" min-width="90" />
        <el-table-column prop="qtyOnHand" label="现存量" min-width="100" />
        <el-table-column prop="qtyLocked" label="锁定量" min-width="100" />
        <el-table-column prop="qtyAvailable" label="可用量" min-width="100" />
        <el-table-column prop="safetyStock" label="安全库存" min-width="100" />
        <el-table-column prop="warningText" label="预警状态" min-width="100" />
        <el-table-column label="操作" width="220" fixed="right">
          <template slot-scope="{ row }">
            <el-button
              v-permission="['inventory:stock:update']"
              type="text"
              @click="openSafetyStockDialog(row)"
            >设置安全库存</el-button>
            <el-button type="text" @click="openDistributionDialog(row)">库位分布</el-button>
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

    <el-dialog title="库存流水" :visible.sync="recordVisible" width="960px">
      <el-form :inline="true" :model="recordQueryForm" @submit.native.prevent>
        <el-form-item>
          <el-input
            v-model="recordQueryForm.keyword"
            placeholder="搜索流水号/业务单号"
            clearable
            @keyup.enter.native="handleRecordSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRecordSearch">查询</el-button>
          <el-button @click="handleRecordReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="recordLoading" :data="recordTableData" border stripe>
        <el-table-column prop="recordNo" label="流水号" min-width="180" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="locationCode" label="库位编码" min-width="120" />
        <el-table-column prop="bizTypeText" label="业务类型" min-width="100" />
        <el-table-column prop="bizNo" label="业务单号" min-width="160" />
        <el-table-column prop="changeTypeText" label="变动类型" min-width="100" />
        <el-table-column prop="qtyBefore" label="变动前" min-width="100" />
        <el-table-column prop="qtyChange" label="变动量" min-width="100" />
        <el-table-column prop="qtyAfter" label="变动后" min-width="100" />
        <el-table-column prop="operateTime" label="操作时间" min-width="180" />
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :current-page="recordQueryForm.current"
          :page-size="recordQueryForm.size"
          :page-sizes="[10, 20, 50]"
          :total="recordTotal"
          @current-change="handleRecordCurrentChange"
          @size-change="handleRecordSizeChange"
        />
      </div>
    </el-dialog>

    <el-dialog
      :title="`${distributionProductName || '商品'}库位分布`"
      :visible.sync="distributionVisible"
      width="720px"
    >
      <el-table v-loading="distributionLoading" :data="distributionTableData" border stripe>
        <el-table-column prop="locationCode" label="库位编码" min-width="160" />
        <el-table-column prop="qtyOnHand" label="现存量" min-width="120" />
        <el-table-column prop="qtyLocked" label="锁定量" min-width="120" />
        <el-table-column prop="qtyAvailable" label="可用量" min-width="120" />
      </el-table>
    </el-dialog>

    <el-dialog
      title="设置安全库存"
      :visible.sync="safetyStockVisible"
      width="480px"
      @closed="handleSafetyStockDialogClosed"
    >
      <el-form ref="safetyStockFormRef" :model="safetyStockForm" :rules="safetyStockRules" label-width="90px">
        <el-form-item label="SKU编码">
          <el-input v-model="safetyStockForm.skuCode" disabled />
        </el-form-item>
        <el-form-item label="商品名称">
          <el-input v-model="safetyStockForm.productName" disabled />
        </el-form-item>
        <el-form-item label="安全库存" prop="safetyStock">
          <el-input-number
            v-model="safetyStockForm.safetyStock"
            :min="0"
            :precision="3"
            :step="1"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="safetyStockVisible = false">取消</el-button>
        <el-button type="primary" :loading="safetyStockSubmitLoading" @click="handleSafetyStockSubmit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  exportInventories,
  getInventoryPage,
  getInventoryRecordPage,
  getProductStockLocations,
  updateInventorySafetyStock
} from "@/api/inventory";
import { downloadBlob } from "@/utils/download";

const createDefaultQueryForm = () => ({
  current: 1,
  size: 10,
  skuCode: "",
  productName: "",
  warningStatus: ""
});

export default {
  name: "InventoryStockPage",
  data() {
    return {
      loading: false,
      exporting: false,
      recordLoading: false,
      distributionLoading: false,
      safetyStockSubmitLoading: false,
      recordVisible: false,
      distributionVisible: false,
      safetyStockVisible: false,
      filterExpanded: false,
      total: 0,
      recordTotal: 0,
      distributionProductName: "",
      queryForm: createDefaultQueryForm(),
      tableData: [],
      distributionTableData: [],
      safetyStockForm: {
        productId: null,
        skuCode: "",
        productName: "",
        safetyStock: 0
      },
      safetyStockRules: {
        safetyStock: [{ required: true, message: "请输入安全库存", trigger: "change" }]
      },
      recordQueryForm: {
        current: 1,
        size: 10,
        keyword: ""
      },
      recordTableData: []
    };
  },
  created() {
    this.fetchData();
  },
  computed: {
    activeFilterCount() {
      return [
        this.queryForm.skuCode,
        this.queryForm.productName,
        this.queryForm.warningStatus
      ].filter((item) => String(item || "").trim()).length;
    }
  },
  methods: {
    buildQueryParams(includePage = true) {
      const params = {};
      if (includePage) {
        params.current = this.queryForm.current;
        params.size = this.queryForm.size;
      }
      ["skuCode", "productName", "warningStatus"].forEach((key) => {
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
        const response = await getInventoryPage(this.buildQueryParams());
        const pageData = response.data || {};
        this.tableData = pageData.records || [];
        this.total = pageData.total || 0;
      } finally {
        this.loading = false;
      }
    },
    async fetchRecordData() {
      this.recordLoading = true;
      try {
        const response = await getInventoryRecordPage(this.recordQueryForm);
        const pageData = response.data || {};
        this.recordTableData = pageData.records || [];
        this.recordTotal = pageData.total || 0;
      } finally {
        this.recordLoading = false;
      }
    },
    async openDistributionDialog(row) {
      this.distributionVisible = true;
      this.distributionProductName = row.productName || "";
      this.distributionLoading = true;
      try {
        const response = await getProductStockLocations(row.productId);
        this.distributionTableData = response.data || [];
      } finally {
        this.distributionLoading = false;
      }
    },
    openSafetyStockDialog(row) {
      this.safetyStockForm = {
        productId: row.productId,
        skuCode: row.skuCode || "",
        productName: row.productName || "",
        safetyStock: Number(row.safetyStock || 0)
      };
      this.safetyStockVisible = true;
      this.$nextTick(() => {
        if (this.$refs.safetyStockFormRef) {
          this.$refs.safetyStockFormRef.clearValidate();
        }
      });
    },
    handleSafetyStockSubmit() {
      this.$refs.safetyStockFormRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.safetyStockSubmitLoading = true;
        try {
          await updateInventorySafetyStock(this.safetyStockForm.productId, {
            safetyStock: this.safetyStockForm.safetyStock
          });
          this.$message.success("安全库存设置成功");
          this.safetyStockVisible = false;
          this.fetchData();
        } finally {
          this.safetyStockSubmitLoading = false;
        }
      });
    },
    handleSafetyStockDialogClosed() {
      this.safetyStockForm = {
        productId: null,
        skuCode: "",
        productName: "",
        safetyStock: 0
      };
      this.$nextTick(() => {
        if (this.$refs.safetyStockFormRef) {
          this.$refs.safetyStockFormRef.clearValidate();
        }
      });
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
        const blob = await exportInventories(this.buildQueryParams(false));
        downloadBlob(blob, `库存总览-${new Date().getTime()}.csv`);
      } finally {
        this.exporting = false;
      }
    },
    handleRecordSearch() {
      this.recordQueryForm.current = 1;
      this.fetchRecordData();
    },
    handleRecordReset() {
      this.recordQueryForm = {
        current: 1,
        size: 10,
        keyword: ""
      };
      this.fetchRecordData();
    },
    handleRecordCurrentChange(current) {
      this.recordQueryForm.current = current;
      this.fetchRecordData();
    },
    handleRecordSizeChange(size) {
      this.recordQueryForm.size = size;
      this.recordQueryForm.current = 1;
      this.fetchRecordData();
    }
  }
};
</script>

<style scoped>
.stock-page-card {
  padding: 20px;
}

.stock-filter-panel {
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

.stock-filter-form .el-form-item {
  margin: 0;
}

.stock-filter-form /deep/ .el-form-item__label {
  padding-bottom: 6px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.stock-filter-form /deep/ .el-input,
.stock-filter-form /deep/ .el-select {
  width: 100%;
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

@media (max-width: 1200px) {
  .filter-grid {
    grid-template-columns: repeat(2, minmax(180px, 1fr));
  }
}

@media (max-width: 768px) {
  .filter-grid {
    grid-template-columns: 1fr;
  }

  .filter-actions {
    flex-wrap: wrap;
  }
}
</style>
