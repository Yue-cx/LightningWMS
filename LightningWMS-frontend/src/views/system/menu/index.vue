<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">菜单管理</h1>
      </div>
      <div class="toolbar-actions">
        <el-button v-permission="['system:menu:create']" type="primary" @click="handleCreate(0)">新增顶级菜单</el-button>
      </div>
    </div>

    <section class="page-card" style="padding: 20px">
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        row-key="id"
        default-expand-all
        :tree-props="{ children: 'children' }"
      >
        <el-table-column prop="menuName" label="菜单名称" min-width="180" />
        <el-table-column prop="menuType" label="类型" width="100" />
        <el-table-column prop="path" label="路由路径" min-width="180" show-overflow-tooltip />
        <el-table-column prop="component" label="组件路径" min-width="220" show-overflow-tooltip />
        <el-table-column prop="perms" label="权限标识" min-width="180" show-overflow-tooltip />
        <el-table-column prop="sortNo" label="排序" width="90" />
        <el-table-column label="状态" width="110">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" effect="plain">
              {{ scope.row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template slot-scope="scope">
            <el-button v-permission="['system:menu:create']" type="text" size="small" @click="handleCreate(scope.row.id)">新增子菜单</el-button>
            <el-button v-permission="['system:menu:update']" type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-permission="['system:menu:status']" type="text" size="small" @click="handleToggleStatus(scope.row)">
              {{ scope.row.status === 1 ? "停用" : "启用" }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog
      :title="dialogMode === 'create' ? '新增菜单' : '编辑菜单'"
      :visible.sync="dialogVisible"
      width="620px"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="父级菜单" prop="parentId">
          <el-select v-model="form.parentId" placeholder="请选择父级菜单" style="width: 100%">
            <el-option :value="0" label="顶级菜单" />
            <el-option
              v-for="item in parentOptions"
              :key="item.id"
              :value="item.id"
              :label="item.label"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio label="MENU">菜单</el-radio>
            <el-radio label="BUTTON">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="form.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="form.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="form.perms" placeholder="请输入权限标识" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="请输入 Element 图标类名" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortNo" :min="0" :step="1" controls-position="right" />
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
import { createMenu, getMenuDetail, getMenuTree, updateMenu, updateMenuStatus } from "@/api/menu";

const createDefaultForm = () => ({
  parentId: 0,
  menuName: "",
  menuType: "MENU",
  path: "",
  component: "",
  perms: "",
  icon: "",
  sortNo: 0,
  status: 1,
  remark: ""
});

export default {
  name: "SystemMenuPage",
  data() {
    return {
      loading: false,
      submitLoading: false,
      dialogVisible: false,
      dialogMode: "create",
      editingId: null,
      createDraft: createDefaultForm(),
      tableData: [],
      form: createDefaultForm(),
      rules: {
        parentId: [{ required: true, message: "请选择父级菜单", trigger: "change" }],
        menuName: [{ required: true, message: "请输入菜单名称", trigger: "blur" }],
        menuType: [{ required: true, message: "请选择菜单类型", trigger: "change" }],
        status: [{ required: true, message: "请选择状态", trigger: "change" }]
      }
    };
  },
  computed: {
    parentOptions() {
      const options = [];
      const walk = (list, level = 0) => {
        list.forEach((item) => {
          options.push({
            id: item.id,
            label: `${"　".repeat(level)}${item.menuName}`
          });
          if (item.children && item.children.length) {
            walk(item.children, level + 1);
          }
        });
      };
      walk(this.tableData);
      return options.filter((item) => item.id !== this.editingId);
    }
  },
  created() {
    this.fetchData();
  },
  methods: {
    async fetchData() {
      this.loading = true;
      try {
        const response = await getMenuTree();
        this.tableData = response.data || [];
      } finally {
        this.loading = false;
      }
    },
    handleCreate(parentId = 0) {
      this.dialogMode = "create";
      this.editingId = null;
      this.resetDialogForm({
        ...createDefaultForm(),
        ...this.createDraft,
        parentId
      });
      this.dialogVisible = true;
    },
    async handleEdit(row) {
      this.dialogMode = "edit";
      this.editingId = row.id;
      const response = await getMenuDetail(row.id);
      this.form = {
        ...createDefaultForm(),
        ...(response.data || {})
      };
      this.dialogVisible = true;
    },
    handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.submitLoading = true;
        try {
          const payload = { ...this.form };
          if (this.dialogMode === "create") {
            await createMenu(payload);
            this.$message.success("新增菜单成功");
            this.createDraft = createDefaultForm();
            this.resetDialogForm(createDefaultForm());
          } else {
            await updateMenu(this.editingId, payload);
            this.$message.success("更新菜单成功");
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
      await this.$confirm(`确认${actionText}菜单「${row.menuName}」吗？`, "提示", {
        type: "warning"
      });
      await updateMenuStatus(row.id, { status: targetStatus });
      this.$message.success(`菜单已${actionText}`);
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
