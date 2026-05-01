<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">字典管理</h1>
      </div>
      <div class="toolbar-actions">
        <el-button v-permission="['system:dict:create']" type="primary" @click="handleCreateType">新增字典类型</el-button>
        <el-button
          v-permission="['system:dict:create']"
          type="success"
          :disabled="!selectedType"
          @click="handleCreateData"
        >
          新增字典数据
        </el-button>
      </div>
    </div>

    <section class="page-card" style="padding: 20px; margin-bottom: 20px">
      <div class="section-header">
        <span class="section-title">字典类型</span>
      </div>

      <el-form :inline="true" :model="typeQueryForm" @submit.native.prevent>
        <el-form-item>
          <el-input
            v-model="typeQueryForm.keyword"
            placeholder="搜索字典名称/编码"
            clearable
            @keyup.enter.native="handleTypeSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleTypeSearch">查询</el-button>
          <el-button @click="handleTypeReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table
        ref="typeTableRef"
        v-loading="typeLoading"
        :data="typeTableData"
        border
        stripe
        highlight-current-row
        @current-change="handleTypeCurrentChange"
      >
        <el-table-column prop="dictName" label="字典名称" min-width="150" />
        <el-table-column prop="dictCode" label="字典编码" min-width="150" />
        <el-table-column prop="dataCount" label="数据条数" width="110" />
        <el-table-column label="状态" width="110">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" effect="plain">
              {{ scope.row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="220" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="setSelectedType(scope.row)">查看数据</el-button>
            <el-button v-permission="['system:dict:update']" type="text" size="small" @click="handleEditType(scope.row)">编辑</el-button>
            <el-button v-permission="['system:dict:status']" type="text" size="small" @click="handleToggleTypeStatus(scope.row)">
              {{ scope.row.status === 1 ? "停用" : "启用" }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :current-page="typeQueryForm.current"
          :page-size="typeQueryForm.size"
          :page-sizes="[5, 10, 20]"
          :total="typeTotal"
          @current-change="handleTypeCurrentPageChange"
          @size-change="handleTypeSizeChange"
        />
      </div>
    </section>

    <section class="page-card" style="padding: 20px">
      <div class="section-header">
        <div>
          <span class="section-title">字典数据</span>
          <span v-if="selectedType" class="section-subtitle">当前字典：{{ selectedType.dictName }}（{{ selectedType.dictCode }}）</span>
          <span v-else class="section-subtitle">请先选择一个字典类型</span>
        </div>
      </div>

      <el-form :inline="true" :model="dataQueryForm" @submit.native.prevent>
        <el-form-item>
          <el-input
            v-model="dataQueryForm.keyword"
            placeholder="搜索标签/值"
            clearable
            :disabled="!selectedType"
            @keyup.enter.native="handleDataSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :disabled="!selectedType" @click="handleDataSearch">查询</el-button>
          <el-button :disabled="!selectedType" @click="handleDataReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="dataLoading" :data="dataTableData" border stripe>
        <el-table-column prop="label" label="标签" min-width="140" />
        <el-table-column prop="value" label="值" min-width="140" />
        <el-table-column prop="sortNo" label="排序" width="90" />
        <el-table-column label="状态" width="110">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" effect="plain">
              {{ scope.row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template slot-scope="scope">
            <el-button v-permission="['system:dict:update']" type="text" size="small" @click="handleEditData(scope.row)">编辑</el-button>
            <el-button v-permission="['system:dict:status']" type="text" size="small" @click="handleToggleDataStatus(scope.row)">
              {{ scope.row.status === 1 ? "停用" : "启用" }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :current-page="dataQueryForm.current"
          :page-size="dataQueryForm.size"
          :page-sizes="[5, 10, 20]"
          :total="dataTotal"
          @current-change="handleDataCurrentPageChange"
          @size-change="handleDataSizeChange"
        />
      </div>
    </section>

    <el-dialog
      :title="typeDialogMode === 'create' ? '新增字典类型' : '编辑字典类型'"
      :visible.sync="typeDialogVisible"
      width="560px"
      @closed="handleTypeDialogClosed"
    >
      <el-form ref="typeFormRef" :model="typeForm" :rules="typeRules" label-width="90px">
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="typeForm.dictName" placeholder="请输入字典名称" />
        </el-form-item>
        <el-form-item label="字典编码" prop="dictCode">
          <el-input v-model="typeForm.dictCode" placeholder="请输入字典编码" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="typeForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="typeForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="handleTypeCancel">取消</el-button>
        <el-button v-if="typeDialogMode === 'create'" @click="handleTypeFormReset">重置</el-button>
        <el-button type="primary" :loading="typeSubmitLoading" @click="handleTypeSubmit">保存</el-button>
      </div>
    </el-dialog>

    <el-dialog
      :title="dataDialogMode === 'create' ? '新增字典数据' : '编辑字典数据'"
      :visible.sync="dataDialogVisible"
      width="560px"
      @closed="handleDataDialogClosed"
    >
      <el-form ref="dataFormRef" :model="dataForm" :rules="dataRules" label-width="90px">
        <el-form-item label="所属字典">
          <el-input :value="selectedType ? `${selectedType.dictName}（${selectedType.dictCode}）` : ''" disabled />
        </el-form-item>
        <el-form-item label="标签" prop="label">
          <el-input v-model="dataForm.label" placeholder="请输入字典标签" />
        </el-form-item>
        <el-form-item label="值" prop="value">
          <el-input v-model="dataForm.value" placeholder="请输入字典值" />
        </el-form-item>
        <el-form-item label="排序" prop="sortNo">
          <el-input-number v-model="dataForm.sortNo" :min="0" :step="1" controls-position="right" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="dataForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="dataForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="handleDataCancel">取消</el-button>
        <el-button v-if="dataDialogMode === 'create'" @click="handleDataFormReset">重置</el-button>
        <el-button type="primary" :loading="dataSubmitLoading" @click="handleDataSubmit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  createDictData,
  createDictType,
  getDictDataDetail,
  getDictDataPage,
  getDictTypeDetail,
  getDictTypePage,
  updateDictData,
  updateDictDataStatus,
  updateDictType,
  updateDictTypeStatus
} from "@/api/dict";

const createDefaultTypeForm = () => ({
  dictName: "",
  dictCode: "",
  status: 1,
  remark: ""
});

const createDefaultDataForm = () => ({
  dictTypeCode: "",
  label: "",
  value: "",
  sortNo: 0,
  status: 1,
  remark: ""
});

export default {
  name: "SystemDictPage",
  data() {
    return {
      typeLoading: false,
      dataLoading: false,
      typeSubmitLoading: false,
      dataSubmitLoading: false,
      typeDialogVisible: false,
      dataDialogVisible: false,
      typeDialogMode: "create",
      dataDialogMode: "create",
      editingTypeId: null,
      editingDataId: null,
      createTypeDraft: createDefaultTypeForm(),
      createDataDraft: createDefaultDataForm(),
      selectedType: null,
      typeTotal: 0,
      dataTotal: 0,
      typeQueryForm: {
        current: 1,
        size: 5,
        keyword: ""
      },
      dataQueryForm: {
        current: 1,
        size: 10,
        keyword: ""
      },
      typeTableData: [],
      dataTableData: [],
      typeForm: createDefaultTypeForm(),
      dataForm: createDefaultDataForm(),
      typeRules: {
        dictName: [{ required: true, message: "请输入字典名称", trigger: "blur" }],
        dictCode: [{ required: true, message: "请输入字典编码", trigger: "blur" }],
        status: [{ required: true, message: "请选择状态", trigger: "change" }]
      },
      dataRules: {
        label: [{ required: true, message: "请输入字典标签", trigger: "blur" }],
        value: [{ required: true, message: "请输入字典值", trigger: "blur" }],
        status: [{ required: true, message: "请选择状态", trigger: "change" }]
      }
    };
  },
  created() {
    this.fetchTypePage();
  },
  methods: {
    async fetchTypePage() {
      this.typeLoading = true;
      try {
        const response = await getDictTypePage(this.typeQueryForm);
        const pageData = response.data || {};
        this.typeTableData = pageData.records || [];
        this.typeTotal = pageData.total || 0;
        this.syncSelectedType();
      } finally {
        this.typeLoading = false;
      }
    },
    async fetchDataPage() {
      if (!this.selectedType) {
        this.dataTableData = [];
        this.dataTotal = 0;
        return;
      }
      this.dataLoading = true;
      try {
        const response = await getDictDataPage({
          ...this.dataQueryForm,
          dictTypeCode: this.selectedType.dictCode
        });
        const pageData = response.data || {};
        this.dataTableData = pageData.records || [];
        this.dataTotal = pageData.total || 0;
      } finally {
        this.dataLoading = false;
      }
    },
    syncSelectedType() {
      if (!this.typeTableData.length) {
        this.selectedType = null;
        this.dataTableData = [];
        this.dataTotal = 0;
        return;
      }
      const matched = this.typeTableData.find((item) => this.selectedType && item.id === this.selectedType.id);
      const nextSelected = matched || this.typeTableData[0];
      this.selectedType = nextSelected;
      this.$nextTick(() => {
        if (this.$refs.typeTableRef) {
          this.$refs.typeTableRef.setCurrentRow(nextSelected);
        }
      });
      this.fetchDataPage();
    },
    setSelectedType(row) {
      if (!row) {
        return;
      }
      this.selectedType = row;
      this.dataQueryForm.current = 1;
      this.fetchDataPage();
      this.$nextTick(() => {
        if (this.$refs.typeTableRef) {
          this.$refs.typeTableRef.setCurrentRow(row);
        }
      });
    },
    handleTypeCurrentChange(row) {
      if (!row || (this.selectedType && this.selectedType.id === row.id)) {
        return;
      }
      this.setSelectedType(row);
    },
    handleTypeSearch() {
      this.typeQueryForm.current = 1;
      this.fetchTypePage();
    },
    handleTypeReset() {
      this.typeQueryForm = {
        current: 1,
        size: 5,
        keyword: ""
      };
      this.fetchTypePage();
    },
    handleTypeCurrentPageChange(current) {
      this.typeQueryForm.current = current;
      this.fetchTypePage();
    },
    handleTypeSizeChange(size) {
      this.typeQueryForm.size = size;
      this.typeQueryForm.current = 1;
      this.fetchTypePage();
    },
    handleDataSearch() {
      this.dataQueryForm.current = 1;
      this.fetchDataPage();
    },
    handleDataReset() {
      this.dataQueryForm = {
        current: 1,
        size: 10,
        keyword: ""
      };
      this.fetchDataPage();
    },
    handleDataCurrentPageChange(current) {
      this.dataQueryForm.current = current;
      this.fetchDataPage();
    },
    handleDataSizeChange(size) {
      this.dataQueryForm.size = size;
      this.dataQueryForm.current = 1;
      this.fetchDataPage();
    },
    handleCreateType() {
      this.typeDialogMode = "create";
      this.editingTypeId = null;
      this.resetTypeDialogForm(this.createTypeDraft);
      this.typeDialogVisible = true;
    },
    async handleEditType(row) {
      this.typeDialogMode = "edit";
      this.editingTypeId = row.id;
      const response = await getDictTypeDetail(row.id);
      this.typeForm = {
        ...createDefaultTypeForm(),
        ...(response.data || {})
      };
      this.typeDialogVisible = true;
    },
    handleCreateData() {
      if (!this.selectedType) {
        this.$message.warning("请先选择字典类型");
        return;
      }
      this.dataDialogMode = "create";
      this.editingDataId = null;
      this.resetDataDialogForm({
        ...createDefaultDataForm(),
        ...this.createDataDraft,
        dictTypeCode: this.selectedType.dictCode
      });
      this.dataDialogVisible = true;
    },
    async handleEditData(row) {
      this.dataDialogMode = "edit";
      this.editingDataId = row.id;
      const response = await getDictDataDetail(row.id);
      this.dataForm = {
        ...createDefaultDataForm(),
        ...(response.data || {})
      };
      this.dataDialogVisible = true;
    },
    handleTypeSubmit() {
      this.$refs.typeFormRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.typeSubmitLoading = true;
        try {
          const payload = { ...this.typeForm };
          if (this.typeDialogMode === "create") {
            await createDictType(payload);
            this.$message.success("新增字典类型成功");
            this.createTypeDraft = createDefaultTypeForm();
            this.resetTypeDialogForm(createDefaultTypeForm());
          } else {
            await updateDictType(this.editingTypeId, payload);
            this.$message.success("更新字典类型成功");
          }
          this.typeDialogVisible = false;
          this.typeQueryForm.current = 1;
          await this.fetchTypePage();
        } finally {
          this.typeSubmitLoading = false;
        }
      });
    },
    handleTypeCancel() {
      this.typeDialogVisible = false;
    },
    handleTypeFormReset() {
      this.createTypeDraft = createDefaultTypeForm();
      this.resetTypeDialogForm(createDefaultTypeForm());
    },
    handleDataSubmit() {
      this.$refs.dataFormRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.dataSubmitLoading = true;
        try {
          const payload = {
            ...this.dataForm,
            dictTypeCode: this.selectedType ? this.selectedType.dictCode : this.dataForm.dictTypeCode
          };
          if (this.dataDialogMode === "create") {
            await createDictData(payload);
            this.$message.success("新增字典数据成功");
            this.createDataDraft = createDefaultDataForm();
            this.resetDataDialogForm({
              ...createDefaultDataForm(),
              dictTypeCode: this.selectedType ? this.selectedType.dictCode : ""
            });
          } else {
            await updateDictData(this.editingDataId, payload);
            this.$message.success("更新字典数据成功");
          }
          this.dataDialogVisible = false;
          this.dataQueryForm.current = 1;
          this.fetchDataPage();
          this.fetchTypePage();
        } finally {
          this.dataSubmitLoading = false;
        }
      });
    },
    handleDataCancel() {
      this.dataDialogVisible = false;
    },
    handleDataFormReset() {
      this.createDataDraft = createDefaultDataForm();
      this.resetDataDialogForm({
        ...createDefaultDataForm(),
        dictTypeCode: this.selectedType ? this.selectedType.dictCode : ""
      });
    },
    async handleToggleTypeStatus(row) {
      const targetStatus = row.status === 1 ? 0 : 1;
      const actionText = targetStatus === 1 ? "启用" : "停用";
      await this.$confirm(`确认${actionText}字典类型「${row.dictName}」吗？`, "提示", {
        type: "warning"
      });
      await updateDictTypeStatus(row.id, { status: targetStatus });
      this.$message.success(`字典类型已${actionText}`);
      this.fetchTypePage();
    },
    async handleToggleDataStatus(row) {
      const targetStatus = row.status === 1 ? 0 : 1;
      const actionText = targetStatus === 1 ? "启用" : "停用";
      await this.$confirm(`确认${actionText}字典数据「${row.label}」吗？`, "提示", {
        type: "warning"
      });
      await updateDictDataStatus(row.id, { status: targetStatus });
      this.$message.success(`字典数据已${actionText}`);
      this.fetchDataPage();
    },
    handleTypeDialogClosed() {
      if (this.typeDialogMode === "create") {
        this.createTypeDraft = {
          ...createDefaultTypeForm(),
          ...this.typeForm
        };
      } else {
        this.resetTypeDialogForm(createDefaultTypeForm());
      }
      this.typeDialogMode = "create";
      this.editingTypeId = null;
    },
    handleDataDialogClosed() {
      if (this.dataDialogMode === "create") {
        this.createDataDraft = {
          ...createDefaultDataForm(),
          ...this.dataForm
        };
      } else {
        this.resetDataDialogForm(createDefaultDataForm());
      }
      this.dataDialogMode = "create";
      this.editingDataId = null;
    },
    resetTypeDialogForm(formData = createDefaultTypeForm()) {
      this.typeForm = {
        ...createDefaultTypeForm(),
        ...formData
      };
      this.$nextTick(() => {
        if (this.$refs.typeFormRef) {
          this.$refs.typeFormRef.clearValidate();
        }
      });
    },
    resetDataDialogForm(formData = createDefaultDataForm()) {
      this.dataForm = {
        ...createDefaultDataForm(),
        ...formData
      };
      this.$nextTick(() => {
        if (this.$refs.dataFormRef) {
          this.$refs.dataFormRef.clearValidate();
        }
      });
    }
  }
};
</script>

<style scoped>
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.section-subtitle {
  margin-left: 12px;
  color: #6b7280;
  font-size: 13px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
