<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">用户管理</h1>
      </div>
      <div class="toolbar-actions">
        <el-button v-permission="['system:user:create']" type="primary" @click="handleCreate">新增用户</el-button>
      </div>
    </div>

    <section class="page-card user-page-card">
      <div class="user-filter-panel">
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
          <el-button
            v-if="activeFilterCount > 0"
            size="small"
            icon="el-icon-refresh-left"
            @click="handleReset"
          >
            重置条件
          </el-button>
        </div>

        <el-collapse-transition>
          <div v-show="filterExpanded" class="filter-body">
            <el-form :model="queryForm" class="user-filter-form" label-position="top" @submit.native.prevent>
              <div class="filter-grid">
                <el-form-item label="账号">
                  <el-input
                    v-model="queryForm.username"
                    placeholder="请输入账号"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="姓名">
                  <el-input
                    v-model="queryForm.realName"
                    placeholder="请输入姓名"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="角色">
                  <el-select v-model="queryForm.roleId" placeholder="请选择角色" clearable>
                    <el-option
                      v-for="item in roleOptions"
                      :key="item.id"
                      :label="item.roleName"
                      :value="item.id"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="状态">
                  <el-select v-model="queryForm.status" placeholder="请选择状态" clearable>
                    <el-option label="启用" :value="1" />
                    <el-option label="停用" :value="0" />
                  </el-select>
                </el-form-item>
                <el-form-item label="手机号">
                  <el-input
                    v-model="queryForm.phone"
                    placeholder="请输入手机号"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input
                    v-model="queryForm.email"
                    placeholder="请输入邮箱"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <div class="filter-actions">
                  <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
                  <el-button icon="el-icon-refresh-left" @click="handleReset">重置</el-button>
                  <el-button
                    v-permission="['system:user:view']"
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
        <el-table-column label="头像" width="86" align="center">
          <template slot-scope="scope">
            <div class="user-avatar-cell">
              <img :src="resolveAvatarUrl(scope.row.avatar)" alt="用户头像" />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="账号" min-width="140" />
        <el-table-column prop="realName" label="姓名" min-width="120" />
        <el-table-column prop="roleName" label="角色" min-width="160" />
        <el-table-column label="状态" min-width="110">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" effect="plain">
              {{ scope.row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="140" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="260" fixed="right" class-name="user-action-column" label-class-name="user-action-column">
          <template slot-scope="scope">
            <el-button v-permission="['system:user:update']" type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-permission="['system:user:role']" type="text" size="small" @click="handleOpenRoleDialog(scope.row)">分配角色</el-button>
            <el-button v-permission="['system:user:status']" type="text" size="small" @click="handleToggleStatus(scope.row)">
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
      :title="dialogMode === 'create' ? '新增用户' : '编辑用户'"
      :visible.sync="dialogVisible"
      width="620px"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="头像">
          <div class="avatar-editor">
            <el-upload
              action="#"
              :show-file-list="false"
              :http-request="handleAvatarUpload"
              :before-upload="beforeAvatarUpload"
            >
              <div class="avatar-editor__preview">
                <img :src="formAvatarUrl" alt="用户头像" />
                <div class="avatar-editor__mask">上传</div>
              </div>
            </el-upload>
            <div class="avatar-editor__meta">
              <div>支持 JPG、PNG、WEBP、GIF，大小不超过 2MB</div>
              <el-button v-if="form.avatar" type="text" @click="clearAvatar">移除头像</el-button>
            </div>
          </div>
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="账号" prop="username">
              <el-input v-model="form.username" placeholder="请输入账号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="密码" prop="password" :required="dialogMode === 'create'">
              <el-input
                v-model="form.password"
                type="password"
                show-password
                :placeholder="dialogMode === 'create' ? '请输入初始密码' : '留空则不修改密码'"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="姓名" prop="realName">
              <el-input v-model="form.realName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色" prop="roleIds">
              <el-select v-model="form.roleIds" multiple collapse-tags placeholder="请选择角色" style="width: 100%">
                <el-option
                  v-for="item in roleOptions"
                  :key="item.id"
                  :label="item.roleName"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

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

    <el-dialog
      :title="roleAssignName ? `分配角色 - ${roleAssignName}` : '分配角色'"
      :visible.sync="roleDialogVisible"
      width="520px"
      @closed="handleRoleDialogClosed"
    >
      <el-form :model="roleForm" label-width="90px">
        <el-form-item label="用户">
          <el-input :value="roleAssignName" disabled />
        </el-form-item>
        <el-form-item label="角色" required>
          <el-select v-model="roleForm.roleIds" multiple collapse-tags placeholder="请选择角色" style="width: 100%">
            <el-option
              v-for="item in roleOptions"
              :key="item.id"
              :label="item.roleName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button v-permission="['system:user:role']" type="primary" :loading="roleSubmitLoading" @click="handleSubmitRoles">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  createUser,
  exportUsers,
  getRoleOptions,
  getUserDetail,
  getUserPage,
  updateUser,
  updateUserRoles,
  updateUserStatus
} from "@/api/user";
import { uploadAvatar } from "@/api/file";
import { downloadBlob } from "@/utils/download";
import { resolveAvatarUrl as resolveAvatarFileUrl } from "@/utils/file-url";

const createDefaultForm = () => ({
  username: "",
  password: "",
  realName: "",
  phone: "",
  email: "",
  avatar: "",
  roleIds: [],
  status: 1,
  remark: ""
});

const createDefaultRoleForm = () => ({
  roleIds: []
});

const createDefaultQueryForm = () => ({
  current: 1,
  size: 10,
  username: "",
  realName: "",
  roleId: null,
  status: null,
  phone: "",
  email: ""
});

const validatePhone = (rule, value, callback) => {
  if (!value) {
    callback();
    return;
  }
  const normalizedValue = String(value).trim();
  if (/^1[3-9]\d{9}$/.test(normalizedValue)) {
    callback();
    return;
  }
  callback(new Error("请输入正确的手机号"));
};

const validateEmail = (rule, value, callback) => {
  if (!value) {
    callback();
    return;
  }
  const normalizedValue = String(value).trim();
  if (/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(normalizedValue)) {
    callback();
    return;
  }
  callback(new Error("请输入正确的邮箱"));
};

export default {
  name: "SystemUserPage",
  data() {
    return {
      loading: false,
      exporting: false,
      submitLoading: false,
      roleSubmitLoading: false,
      dialogVisible: false,
      roleDialogVisible: false,
      dialogMode: "create",
      editingId: null,
      editingSnapshot: null,
      createDraft: createDefaultForm(),
      roleAssignId: null,
      roleAssignName: "",
      total: 0,
      roleOptions: [],
      filterExpanded: false,
      queryForm: createDefaultQueryForm(),
      tableData: [],
      form: createDefaultForm(),
      roleForm: createDefaultRoleForm(),
      rules: {
        username: [{ required: true, message: "请输入账号", trigger: "blur" }],
        password: [
          {
            validator: (rule, value, callback) => {
              if (this.dialogMode === "create" && !value) {
                callback(new Error("请输入初始密码"));
                return;
              }
              callback();
            },
            trigger: "blur"
          }
        ],
        realName: [{ required: true, message: "请输入姓名", trigger: "blur" }],
        phone: [{ validator: validatePhone, trigger: "blur" }],
        email: [{ validator: validateEmail, trigger: "blur" }],
        roleIds: [{ type: "array", required: true, message: "请选择角色", trigger: "change" }]
      }
    };
  },
  created() {
    this.initializePage();
  },
  computed: {
    formAvatarUrl() {
      return resolveAvatarFileUrl(this.form.avatar);
    },
    activeFilterCount() {
      const textFields = [
        this.queryForm.username,
        this.queryForm.realName,
        this.queryForm.phone,
        this.queryForm.email
      ];
      const textCount = textFields.filter((item) => String(item || "").trim()).length;
      const roleCount = this.queryForm.roleId !== null && this.queryForm.roleId !== undefined && this.queryForm.roleId !== "" ? 1 : 0;
      const statusCount = this.queryForm.status !== null && this.queryForm.status !== undefined && this.queryForm.status !== "" ? 1 : 0;
      return textCount + roleCount + statusCount;
    }
  },
  methods: {
    async initializePage() {
      await Promise.all([this.fetchData(), this.fetchRoleOptions()]);
    },
    async fetchRoleOptions() {
      const response = await getRoleOptions();
      this.roleOptions = response.data || [];
    },
    async fetchData() {
      this.loading = true;
      try {
        const response = await getUserPage(this.buildQueryParams(true));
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
        const blob = await exportUsers(this.buildQueryParams(false));
        downloadBlob(blob, `用户列表-${new Date().getTime()}.csv`);
      } finally {
        this.exporting = false;
      }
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
      const response = await getUserDetail(row.id);
      this.form = {
        ...createDefaultForm(),
        ...(response.data || {}),
        roleIds: (response.data && response.data.roleIds) || [],
        password: ""
      };
      this.editingSnapshot = this.createComparableUser(this.form);
      this.dialogVisible = true;
    },
    async handleOpenRoleDialog(row) {
      const response = await getUserDetail(row.id);
      this.roleAssignId = row.id;
      this.roleAssignName = row.realName || row.username || "";
      this.roleForm = {
        roleIds: (response.data && response.data.roleIds) || []
      };
      this.roleDialogVisible = true;
    },
    async handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        if (this.dialogMode === "create" && !this.form.password) {
          this.$message.error("新增用户时请输入初始密码");
          return;
        }
        this.submitLoading = true;
        try {
          const payload = { ...this.form };
          if (this.dialogMode === "create") {
            await createUser(payload);
            this.$message.success("新增用户成功");
            this.createDraft = createDefaultForm();
            this.resetDialogForm(createDefaultForm());
          } else {
            if (!this.hasUserFormChanged()) {
              this.$message.warning("当前用户信息没有任何改动");
              return;
            }
            await updateUser(this.editingId, payload);
            this.$message.success("更新用户成功");
          }
          this.dialogVisible = false;
          this.fetchData();
        } finally {
          this.submitLoading = false;
        }
      });
    },
    async handleSubmitRoles() {
      if (!this.roleForm.roleIds || !this.roleForm.roleIds.length) {
        this.$message.error("请至少选择一个角色");
        return;
      }
      this.roleSubmitLoading = true;
      try {
        await updateUserRoles(this.roleAssignId, { roleIds: this.roleForm.roleIds });
        this.$message.success("角色分配成功");
        this.roleDialogVisible = false;
        this.fetchData();
      } finally {
        this.roleSubmitLoading = false;
      }
    },
    handleCancel() {
      this.dialogVisible = false;
    },
    handleFormReset() {
      this.createDraft = createDefaultForm();
      this.resetDialogForm(createDefaultForm());
    },
    beforeAvatarUpload(file) {
      const isImage = ["image/jpeg", "image/png", "image/webp", "image/gif"].includes(file.type) ||
        /\.(jpe?g|png|webp|gif)$/i.test(file.name || "");
      if (!isImage) {
        this.$message.error("头像仅支持 JPG、PNG、WEBP、GIF 格式");
        return false;
      }
      if (file.size / 1024 / 1024 > 2) {
        this.$message.error("头像大小不能超过 2MB");
        return false;
      }
      return true;
    },
    async handleAvatarUpload(options) {
      try {
        const response = await uploadAvatar(options.file);
        this.form.avatar = response.data && response.data.url ? response.data.url : "";
        this.$message.success("头像上传成功");
        if (options.onSuccess) {
          options.onSuccess(response);
        }
      } catch (error) {
        if (options.onError) {
          options.onError(error);
        }
      }
    },
    clearAvatar() {
      this.form.avatar = "";
    },
    async handleToggleStatus(row) {
      const targetStatus = row.status === 1 ? 0 : 1;
      const actionText = targetStatus === 1 ? "启用" : "停用";
      await this.$confirm(`确认${actionText}用户「${row.realName}」吗？`, "提示", {
        type: "warning"
      });
      await updateUserStatus(row.id, { status: targetStatus });
      this.$message.success(`用户已${actionText}`);
      this.fetchData();
    },
    handleDialogClosed() {
      if (this.dialogMode === "create") {
        this.createDraft = {
          ...createDefaultForm(),
          ...this.form,
          roleIds: [...(this.form.roleIds || [])]
        };
      } else {
        this.resetDialogForm(createDefaultForm());
      }
      this.dialogMode = "create";
      this.editingId = null;
      this.editingSnapshot = null;
    },
    handleRoleDialogClosed() {
      this.roleAssignId = null;
      this.roleAssignName = "";
      this.roleForm = createDefaultRoleForm();
    },
    resetDialogForm(formData = createDefaultForm()) {
      this.form = {
        ...createDefaultForm(),
        ...formData,
        roleIds: [...((formData && formData.roleIds) || [])]
      };
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate();
        }
      });
    },
    buildQueryParams(includePage = true) {
      const params = {};
      if (includePage) {
        params.current = this.queryForm.current;
        params.size = this.queryForm.size;
      }
      ["username", "realName", "phone", "email"].forEach((key) => {
        if (this.queryForm[key]) {
          params[key] = this.queryForm[key];
        }
      });
      if (this.queryForm.roleId !== null && this.queryForm.roleId !== undefined && this.queryForm.roleId !== "") {
        params.roleId = this.queryForm.roleId;
      }
      if (this.queryForm.status !== null && this.queryForm.status !== undefined && this.queryForm.status !== "") {
        params.status = this.queryForm.status;
      }
      return params;
    },
    createComparableUser(formData) {
      return {
        username: this.normalizeText(formData.username),
        password: this.normalizeText(formData.password),
        realName: this.normalizeText(formData.realName),
        phone: this.normalizeText(formData.phone),
        email: this.normalizeText(formData.email),
        avatar: this.normalizeText(formData.avatar),
        roleIds: [...(formData.roleIds || [])].sort((left, right) => left - right),
        status: formData.status,
        remark: this.normalizeText(formData.remark)
      };
    },
    hasUserFormChanged() {
      if (this.dialogMode !== "edit" || !this.editingSnapshot) {
        return true;
      }
      const current = this.createComparableUser(this.form);
      return JSON.stringify(current) !== JSON.stringify(this.editingSnapshot);
    },
    resolveAvatarUrl(url) {
      return resolveAvatarFileUrl(url);
    },
    normalizeText(value) {
      return value === null || value === undefined ? "" : String(value).trim();
    }
  }
};
</script>

<style scoped>
.user-page-card {
  padding: 20px;
}

.user-filter-panel {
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

.user-filter-form .el-form-item {
  margin: 0;
}

.user-filter-form /deep/ .el-form-item__label {
  padding-bottom: 6px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.user-filter-form /deep/ .el-input,
.user-filter-form /deep/ .el-select {
  width: 100%;
}

.user-filter-form /deep/ .el-input__inner {
  height: 38px;
  border-color: #d9e5f1;
  border-radius: 10px;
  background-color: #fff;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}

.user-filter-form /deep/ .el-input__inner:focus {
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

.user-page-card /deep/ .user-action-column {
  border-left: 1px solid #ebeef5;
}

.user-page-card /deep/ .el-table__fixed-right::before {
  background-color: #ebeef5;
}

.user-avatar-cell {
  display: inline-grid;
  width: 38px;
  height: 38px;
  place-items: center;
  overflow: hidden;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563eb, #14b8a6);
  color: #fff;
  font-size: 15px;
  font-weight: 800;
  box-shadow: 0 6px 14px rgba(37, 99, 235, 0.16);
}

.user-avatar-cell img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-editor {
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar-editor__preview {
  position: relative;
  display: grid;
  width: 76px;
  height: 76px;
  place-items: center;
  overflow: hidden;
  border: 1px solid #dbe7f3;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563eb, #14b8a6);
  color: #fff;
  cursor: pointer;
  font-size: 28px;
  font-weight: 800;
  box-shadow: 0 12px 24px rgba(37, 99, 235, 0.15);
}

.avatar-editor__preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-editor__mask {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgba(15, 23, 42, 0.48);
  color: #fff;
  font-size: 13px;
  font-weight: 700;
  opacity: 0;
  transition: opacity 0.18s ease;
}

.avatar-editor__preview:hover .avatar-editor__mask {
  opacity: 1;
}

.avatar-editor__meta {
  color: #8492a6;
  font-size: 13px;
  line-height: 1.7;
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
  .user-page-card {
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
