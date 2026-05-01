<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">仓库管理</h1>
      </div>
      <div class="toolbar-actions">
        <el-button
          v-permission="['inventory:warehouse:create']"
          type="primary"
          @click="handleCreate"
        >新增仓库</el-button>
      </div>
    </div>

    <section class="page-card warehouse-page-card">
      <div class="warehouse-filter-panel">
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
            <el-form :model="queryForm" class="warehouse-filter-form" label-position="top" @submit.native.prevent>
              <div class="filter-grid">
                <el-form-item label="仓库编码">
                  <el-input
                    v-model="queryForm.warehouseCode"
                    placeholder="请输入仓库编码"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="仓库名称">
                  <el-input
                    v-model="queryForm.warehouseName"
                    placeholder="请输入仓库名称"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="负责人">
                  <el-input
                    v-model="queryForm.managerName"
                    placeholder="请输入负责人"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="状态">
                  <el-select v-model="queryForm.status" placeholder="请选择状态" clearable>
                    <el-option label="启用" :value="1" />
                    <el-option label="停用" :value="0" />
                  </el-select>
                </el-form-item>
                <el-form-item label="仓库地址">
                  <el-input
                    v-model="queryForm.address"
                    placeholder="请输入仓库地址"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <div class="filter-actions">
                  <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
                  <el-button icon="el-icon-refresh-left" @click="handleReset">重置</el-button>
                  <el-button
                    v-permission="['inventory:warehouse:view']"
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
        <el-table-column prop="warehouseCode" label="仓库编码" min-width="140" />
        <el-table-column prop="warehouseName" label="仓库名称" min-width="180" />
        <el-table-column prop="managerName" label="负责人" min-width="120" />
        <el-table-column prop="contactPhone" label="联系电话" min-width="140" />
        <el-table-column prop="address" label="仓库地址" min-width="220" show-overflow-tooltip />
        <el-table-column label="状态" min-width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" effect="plain">
              {{ scope.row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template slot-scope="scope">
            <el-button
              v-permission="['inventory:warehouse:update']"
              type="text"
              size="small"
              @click="handleEdit(scope.row)"
            >编辑</el-button>
            <el-button
              v-permission="['inventory:warehouse:status']"
              type="text"
              size="small"
              @click="handleToggleStatus(scope.row)"
            >{{ scope.row.status === 1 ? "停用" : "启用" }}</el-button>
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
      :title="dialogMode === 'create' ? '新增仓库' : '编辑仓库'"
      :visible.sync="dialogVisible"
      width="720px"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="10">
            <el-form-item label="仓库编码">
              <el-input
                v-model="form.warehouseCode"
                class="readonly-input"
                :disabled="true"
                :placeholder="dialogMode === 'create' ? '保存后自动生成仓库编码' : ''"
              />
            </el-form-item>
          </el-col>
          <el-col :span="14">
            <el-form-item label="仓库名称" prop="warehouseName">
              <el-input v-model="form.warehouseName" placeholder="请输入仓库名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="负责人" prop="managerUserId">
              <el-select
                v-model="form.managerUserId"
                class="full-width"
                filterable
                clearable
                :loading="managerLoading"
                placeholder="请选择仓库主管"
                @change="handleManagerChange"
              >
                <el-option
                  v-for="item in managerOptions"
                  :key="item.id"
                  :label="`${item.realName}${item.phone ? `（${item.phone}）` : ''}`"
                  :value="item.id"
                >
                  <div class="manager-option">
                    <span class="manager-option-name">{{ item.realName }}</span>
                    <span class="manager-option-meta">{{ item.username }}</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input
                v-model="form.contactPhone"
                class="readonly-input"
                :disabled="true"
                placeholder="选择负责人后自动带出联系电话"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="仓库地址">
          <el-input v-model="form.address" placeholder="请填写或通过地图选择仓库地址">
            <el-button slot="append" icon="el-icon-location-information" @click="openMapPicker">
              地图选址
            </el-button>
          </el-input>
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="handleCancel">取消</el-button>
        <el-button v-if="dialogMode === 'create'" @click="handleFormReset">重置</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">保存</el-button>
      </div>
    </el-dialog>

    <warehouse-address-picker
      :visible.sync="mapDialogVisible"
      :initial-address="form.address"
      @selected="handleAddressSelected"
    />
  </div>
</template>

<script>
import {
  createWarehouse,
  exportWarehouses,
  getWarehouseDetail,
  getWarehouseManagerOptions,
  getWarehousePage,
  updateWarehouse,
  updateWarehouseStatus
} from "@/api/warehouse";
import WarehouseAddressPicker from "@/components/WarehouseAddressPicker.vue";
import { downloadBlob } from "@/utils/download";

const createDefaultQueryForm = () => ({
  current: 1,
  size: 10,
  warehouseCode: "",
  warehouseName: "",
  managerName: "",
  status: "",
  address: ""
});

const createDefaultForm = () => ({
  warehouseCode: "",
  warehouseName: "",
  managerUserId: null,
  managerName: "",
  contactPhone: "",
  address: "",
  longitude: null,
  latitude: null,
  status: 1,
  remark: ""
});

export default {
  name: "InventoryWarehousePage",
  components: {
    WarehouseAddressPicker
  },
  data() {
    return {
      loading: false,
      exporting: false,
      submitLoading: false,
      dialogVisible: false,
      mapDialogVisible: false,
      dialogMode: "create",
      editingId: null,
      managerLoading: false,
      managerOptions: [],
      filterExpanded: false,
      createDraft: createDefaultForm(),
      total: 0,
      queryForm: createDefaultQueryForm(),
      tableData: [],
      form: createDefaultForm(),
      rules: {
        warehouseName: [{ required: true, message: "请输入仓库名称", trigger: "blur" }],
        managerUserId: [{ required: true, message: "请选择负责人", trigger: "change" }],
        status: [{ required: true, message: "请选择状态", trigger: "change" }]
      }
    };
  },
  created() {
    this.fetchData();
    this.fetchManagerOptions();
  },
  computed: {
    activeFilterCount() {
      return [
        this.queryForm.warehouseCode,
        this.queryForm.warehouseName,
        this.queryForm.managerName,
        this.queryForm.status,
        this.queryForm.address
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
      ["warehouseCode", "warehouseName", "managerName", "status", "address"].forEach((key) => {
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
        const response = await getWarehousePage(this.buildQueryParams());
        const pageData = response.data || {};
        this.tableData = pageData.records || [];
        this.total = pageData.total || 0;
      } finally {
        this.loading = false;
      }
    },
    async fetchManagerOptions() {
      this.managerLoading = true;
      try {
        const response = await getWarehouseManagerOptions();
        this.managerOptions = response.data || [];
      } finally {
        this.managerLoading = false;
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
        const blob = await exportWarehouses(this.buildQueryParams(false));
        downloadBlob(blob, `仓库管理-${new Date().getTime()}.csv`);
      } finally {
        this.exporting = false;
      }
    },
    async handleCreate() {
      this.dialogMode = "create";
      this.editingId = null;
      await this.fetchManagerOptions();
      this.resetDialogForm(this.createDraft);
      this.dialogVisible = true;
    },
    async handleEdit(row) {
      this.dialogMode = "edit";
      this.editingId = row.id;
      await this.fetchManagerOptions();
      const response = await getWarehouseDetail(row.id);
      this.form = {
        ...createDefaultForm(),
        ...(response.data || {})
      };
      this.dialogVisible = true;
    },
    handleCancel() {
      this.dialogVisible = false;
    },
    handleFormReset() {
      this.createDraft = createDefaultForm();
      this.resetDialogForm(createDefaultForm());
    },
    handleManagerChange(managerUserId) {
      const selectedManager = this.managerOptions.find((item) => item.id === managerUserId);
      if (!selectedManager) {
        this.form.managerName = "";
        this.form.contactPhone = "";
        return;
      }
      this.form.managerName = selectedManager.realName || "";
      this.form.contactPhone = selectedManager.phone || "";
    },
    openMapPicker() {
      this.mapDialogVisible = true;
    },
    handleAddressSelected(payload) {
      this.form.address = payload && payload.address ? payload.address : "";
      this.form.longitude = payload && payload.lng !== null && payload.lng !== undefined ? payload.lng : null;
      this.form.latitude = payload && payload.lat !== null && payload.lat !== undefined ? payload.lat : null;
    },
    async handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.submitLoading = true;
        try {
          const payload = {
            warehouseName: this.form.warehouseName,
            managerUserId: this.form.managerUserId,
            address: this.form.address,
            longitude: this.form.longitude,
            latitude: this.form.latitude,
            status: this.form.status,
            remark: this.form.remark
          };
          if (this.dialogMode === "create") {
            await createWarehouse(payload);
            this.$message.success("新增仓库成功");
            this.createDraft = createDefaultForm();
            this.resetDialogForm(createDefaultForm());
          } else {
            await updateWarehouse(this.editingId, payload);
            this.$message.success("更新仓库成功");
          }
          this.dialogVisible = false;
          this.fetchData();
        } finally {
          this.submitLoading = false;
        }
      });
    },
    async handleToggleStatus(row) {
      const targetStatus = row.status === 1 ? 0 : 1;
      const actionText = targetStatus === 1 ? "启用" : "停用";
      await this.$confirm(`确认${actionText}仓库「${row.warehouseName}」吗？`, "提示", {
        type: "warning"
      });
      await updateWarehouseStatus(row.id, { status: targetStatus });
      this.$message.success(`仓库已${actionText}`);
      this.fetchData();
    },
    handleDialogClosed() {
      if (this.dialogMode === "create") {
        this.createDraft = {
          ...createDefaultForm(),
          ...this.form
        };
      } else {
        this.resetDialogForm(createDefaultForm());
      }
      this.dialogMode = "create";
      this.editingId = null;
    },
    resetDialogForm(formData = createDefaultForm()) {
      this.form = {
        ...createDefaultForm(),
        ...formData
      };
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate();
        }
      });
    }
  }
};
</script>

<style scoped>
.warehouse-page-card {
  padding: 20px;
}

.warehouse-filter-panel {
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

.warehouse-filter-form .el-form-item {
  margin: 0;
}

.warehouse-filter-form /deep/ .el-form-item__label {
  padding-bottom: 6px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.warehouse-filter-form /deep/ .el-input,
.warehouse-filter-form /deep/ .el-select {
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

.full-width {
  width: 100%;
}

.readonly-input /deep/ .el-input__inner {
  background: #f4f7fb;
  color: #6a7b8a;
  cursor: not-allowed;
}

.manager-option {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.manager-option-name {
  color: #16324f;
  font-weight: 600;
}

.manager-option-meta {
  color: #7d8b98;
  font-size: 12px;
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
