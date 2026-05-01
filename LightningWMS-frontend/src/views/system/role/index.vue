<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">角色管理</h1>
      </div>
      <div class="toolbar-actions">
        <el-button v-permission="['system:role:create']" type="primary" @click="handleCreate">新增角色</el-button>
      </div>
    </div>

    <section class="page-card" style="padding: 20px">
      <el-form :inline="true" :model="queryForm" @submit.native.prevent>
        <el-form-item>
          <el-input
            v-model="queryForm.keyword"
            placeholder="搜索角色编码/名称"
            clearable
            @keyup.enter.native="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="roleCode" label="角色编码" min-width="140" />
        <el-table-column prop="roleName" label="角色名称" min-width="140" />
        <el-table-column prop="dataScopeText" label="数据范围" min-width="140" />
        <el-table-column prop="userCount" label="关联用户数" width="120" />
        <el-table-column label="状态" min-width="110">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" effect="plain">
              {{ scope.row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template slot-scope="scope">
            <el-button v-permission="['system:role:update']" type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-permission="['system:role:status']" type="text" size="small" @click="handleToggleStatus(scope.row)">
              {{ scope.row.status === 1 ? "停用" : "启用" }}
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
      :title="dialogMode === 'create' ? '新增角色' : '编辑角色'"
      :visible.sync="dialogVisible"
      width="560px"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" placeholder="请输入角色编码" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="数据范围" prop="dataScope">
          <el-radio-group v-model="form.dataScope">
            <el-radio label="ALL">全部数据</el-radio>
            <el-radio label="SELF">仅本人数据</el-radio>
          </el-radio-group>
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
  </div>
</template>

<script>
import {
  createRole,
  getRoleDetail,
  getRolePage,
  updateRole,
  updateRoleStatus
} from "@/api/role";

const createDefaultForm = () => ({
  roleCode: "",
  roleName: "",
  dataScope: "SELF",
  status: 1,
  remark: ""
});

export default {
  name: "SystemRolePage",
  data() {
    return {
      loading: false,
      submitLoading: false,
      dialogVisible: false,
      dialogMode: "create",
      editingId: null,
      createDraft: createDefaultForm(),
      total: 0,
      queryForm: {
        current: 1,
        size: 10,
        keyword: ""
      },
      tableData: [],
      form: createDefaultForm(),
      rules: {
        roleCode: [{ required: true, message: "请输入角色编码", trigger: "blur" }],
        roleName: [{ required: true, message: "请输入角色名称", trigger: "blur" }],
        dataScope: [{ required: true, message: "请选择数据范围", trigger: "change" }],
        status: [{ required: true, message: "请选择状态", trigger: "change" }]
      }
    };
  },
  created() {
    this.fetchData();
  },
  methods: {
    async fetchData() {
      this.loading = true;
      try {
        const response = await getRolePage(this.queryForm);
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
      this.queryForm = {
        current: 1,
        size: 10,
        keyword: ""
      };
      this.fetchData();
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
    handleCreate() {
      this.dialogMode = "create";
      this.editingId = null;
      this.resetDialogForm(this.createDraft);
      this.dialogVisible = true;
    },
    async handleEdit(row) {
      this.dialogMode = "edit";
      this.editingId = row.id;
      const response = await getRoleDetail(row.id);
      this.form = {
        ...createDefaultForm(),
        ...(response.data || {})
      };
      this.dialogVisible = true;
    },
    async handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.submitLoading = true;
        try {
          const payload = { ...this.form };
          if (this.dialogMode === "create") {
            await createRole(payload);
            this.$message.success("新增角色成功");
            this.createDraft = createDefaultForm();
            this.resetDialogForm(createDefaultForm());
          } else {
            await updateRole(this.editingId, payload);
            this.$message.success("更新角色成功");
          }
          this.dialogVisible = false;
          this.fetchData();
        } finally {
          this.submitLoading = false;
        }
      });
    },
    handleCancel() {
      this.dialogVisible = false;
    },
    handleFormReset() {
      this.createDraft = createDefaultForm();
      this.resetDialogForm(createDefaultForm());
    },
    async handleToggleStatus(row) {
      const targetStatus = row.status === 1 ? 0 : 1;
      const actionText = targetStatus === 1 ? "启用" : "停用";
      await this.$confirm(`确认${actionText}角色「${row.roleName}」吗？`, "提示", {
        type: "warning"
      });
      await updateRoleStatus(row.id, { status: targetStatus });
      this.$message.success(`角色已${actionText}`);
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
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
