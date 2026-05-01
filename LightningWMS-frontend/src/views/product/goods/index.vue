<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">商品管理</h1>
      </div>
      <div class="toolbar-actions">
        <el-button v-permission="['product:goods:create']" type="primary" @click="handleCreate">新增商品</el-button>
      </div>
    </div>

    <section class="page-card product-page-card">
      <div class="product-filter-panel">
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
            <el-form :model="queryForm" class="product-filter-form" label-position="top" @submit.native.prevent>
              <div class="filter-grid">
                <el-form-item label="商品编码">
                  <el-input v-model="queryForm.skuCode" placeholder="请输入商品编码" clearable @keyup.enter.native="handleSearch" />
                </el-form-item>
                <el-form-item label="商品名称">
                  <el-input v-model="queryForm.productName" placeholder="请输入商品名称" clearable @keyup.enter.native="handleSearch" />
                </el-form-item>
                <el-form-item label="分类">
                  <el-select v-model="queryForm.categoryId" placeholder="请选择分类" clearable>
                    <el-option
                      v-for="item in categoryOptions"
                      :key="item.id"
                      :label="item.categoryName"
                      :value="item.id"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="状态">
                  <el-select v-model="queryForm.status" placeholder="请选择状态" clearable>
                    <el-option label="上架" :value="1" />
                    <el-option label="下架" :value="0" />
                  </el-select>
                </el-form-item>
                <el-form-item label="销售价区间" class="price-range-item">
                  <div class="price-range">
                    <el-input-number
                      v-model="queryForm.minSalePrice"
                      :min="0"
                      :precision="2"
                      :controls="false"
                      placeholder="最低价"
                    />
                    <span class="price-range__separator">至</span>
                    <el-input-number
                      v-model="queryForm.maxSalePrice"
                      :min="0"
                      :precision="2"
                      :controls="false"
                      placeholder="最高价"
                    />
                  </div>
                </el-form-item>
                <div class="filter-actions">
                  <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
                  <el-button icon="el-icon-refresh-left" @click="handleReset">重置</el-button>
                  <el-button
                    v-permission="['product:goods:view']"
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
        <el-table-column label="图片" width="88" align="center">
          <template slot-scope="scope">
            <div class="product-image-cell">
              <img v-if="scope.row.imageUrl" :src="resolveProductImageUrl(scope.row.imageUrl)" alt="商品图片" />
              <span v-else>{{ productInitial(scope.row.productName) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="skuCode" label="商品编码" min-width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="180" />
        <el-table-column prop="categoryName" label="分类" min-width="120" />
        <el-table-column prop="unit" label="单位" min-width="80" />
        <el-table-column prop="salePrice" label="销售价" min-width="100" />
        <el-table-column label="状态" min-width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" effect="plain">
              {{ scope.row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button v-permission="['product:goods:update']" type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-permission="['product:goods:status']" type="text" size="small" @click="handleToggleStatus(scope.row)">
              {{ scope.row.status === 1 ? "下架" : "上架" }}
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
      :title="dialogMode === 'create' ? '新增商品' : '编辑商品'"
      :visible.sync="dialogVisible"
      width="720px"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="商品编码" prop="skuCode">
              <el-input
                v-model="form.skuCode"
                :disabled="true"
                :placeholder="dialogMode === 'create' ? '保存后自动生成商品编码' : '商品编码由系统生成'"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品名称" prop="productName">
              <el-input v-model="form.productName" placeholder="请输入商品名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="商品简称">
              <el-input v-model="form.shortName" placeholder="请输入商品简称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择商品分类" style="width: 100%">
                <el-option
                  v-for="item in categoryOptions"
                  :key="item.id"
                  :label="item.categoryName"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="规格">
              <el-input v-model="form.spec" placeholder="如 250ml/盒" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-input v-model="form.unit" placeholder="如 盒/袋/杯" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="商品图片">
          <div class="product-image-editor">
            <el-upload
              action="#"
              :show-file-list="false"
              :http-request="handleProductImageUpload"
              :before-upload="beforeProductImageUpload"
            >
              <div class="product-image-editor__preview">
                <img v-if="formImageUrl" :src="formImageUrl" alt="商品图片" />
                <span v-else>{{ productInitial(form.productName) }}</span>
                <div class="product-image-editor__mask">上传图片</div>
              </div>
            </el-upload>
            <div class="product-image-editor__meta">
              <div>支持 JPG、PNG、WEBP、GIF，大小不超过 2MB</div>
              <el-button v-if="form.imageUrl" type="text" @click="clearProductImage">移除图片</el-button>
            </div>
          </div>
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="采购价">
              <el-input-number v-model="form.purchasePrice" :min="0" :precision="2" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="销售价" prop="salePrice">
              <el-input-number v-model="form.salePrice" :min="0" :precision="2" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="保质期(天)">
              <el-input-number v-model="form.shelfLifeDays" :min="0" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :label="1">上架</el-radio>
                <el-radio :label="0">下架</el-radio>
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
  </div>
</template>

<script>
import {
  createProduct,
  exportProducts,
  getCategoryOptions,
  getProductDetail,
  getProductPage,
  updateProduct,
  updateProductStatus
} from "@/api/product";
import { uploadProductImage } from "@/api/file";
import { downloadBlob } from "@/utils/download";
import { resolveFileUrl } from "@/utils/file-url";

const createDefaultQueryForm = () => ({
  current: 1,
  size: 10,
  skuCode: "",
  productName: "",
  categoryId: null,
  status: "",
  minSalePrice: null,
  maxSalePrice: null
});

const createDefaultForm = () => ({
  skuCode: "",
  productName: "",
  shortName: "",
  imageUrl: "",
  categoryId: null,
  spec: "",
  unit: "",
  shelfLifeDays: 0,
  purchasePrice: 0,
  salePrice: 0,
  status: 1,
  remark: ""
});

export default {
  name: "ProductGoodsPage",
  data() {
    return {
      loading: false,
      exporting: false,
      submitLoading: false,
      dialogVisible: false,
      dialogMode: "create",
      editingId: null,
      createDraft: createDefaultForm(),
      total: 0,
      categoryOptions: [],
      filterExpanded: false,
      queryForm: createDefaultQueryForm(),
      tableData: [],
      form: createDefaultForm(),
      rules: {
        productName: [{ required: true, message: "请输入商品名称", trigger: "blur" }],
        categoryId: [{ required: true, message: "请选择商品分类", trigger: "change" }],
        unit: [{ required: true, message: "请输入单位", trigger: "blur" }],
        salePrice: [{ required: true, message: "请输入销售价", trigger: "change" }]
      }
    };
  },
  created() {
    this.initializePage();
  },
  computed: {
    formImageUrl() {
      return resolveFileUrl(this.form.imageUrl);
    },
    activeFilterCount() {
      const textFields = [
        this.queryForm.skuCode,
        this.queryForm.productName
      ];
      const textCount = textFields.filter((item) => String(item || "").trim()).length;
      const categoryCount = this.queryForm.categoryId !== null && this.queryForm.categoryId !== undefined && this.queryForm.categoryId !== "" ? 1 : 0;
      const statusCount = this.queryForm.status !== null && this.queryForm.status !== undefined && this.queryForm.status !== "" ? 1 : 0;
      const minPriceCount = this.queryForm.minSalePrice !== null && this.queryForm.minSalePrice !== undefined && this.queryForm.minSalePrice !== "" ? 1 : 0;
      const maxPriceCount = this.queryForm.maxSalePrice !== null && this.queryForm.maxSalePrice !== undefined && this.queryForm.maxSalePrice !== "" ? 1 : 0;
      return textCount + categoryCount + statusCount + minPriceCount + maxPriceCount;
    }
  },
  methods: {
    async initializePage() {
      await Promise.all([this.fetchData(), this.fetchCategoryOptions()]);
    },
    async fetchCategoryOptions() {
      const response = await getCategoryOptions();
      this.categoryOptions = response.data || [];
    },
    async fetchData() {
      this.loading = true;
      try {
        const response = await getProductPage(this.buildQueryParams());
        const pageData = response.data || {};
        this.tableData = pageData.records || [];
        this.total = pageData.total || 0;
        return pageData;
      } finally {
        this.loading = false;
      }
    },
    handleSearch() {
      if (!this.validatePriceRange()) {
        return;
      }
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
      if (!this.validatePriceRange()) {
        return;
      }
      this.exporting = true;
      try {
        const blob = await exportProducts(this.buildQueryParams(false));
        downloadBlob(blob, `商品列表-${new Date().getTime()}.csv`);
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
      const response = await getProductDetail(row.id);
      const detailForm = {
        ...createDefaultForm(),
        ...(response.data || {})
      };
      this.resetDialogForm(detailForm);
      this.dialogVisible = true;
    },
    async handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.submitLoading = true;
        try {
          const payload = {
            ...this.form,
            purchasePrice: Number(this.form.purchasePrice || 0),
            salePrice: Number(this.form.salePrice || 0)
          };
          if (this.dialogMode === "create") {
            await createProduct(payload);
            this.$message.success("新增商品成功");
            this.createDraft = createDefaultForm();
            this.resetDialogForm(createDefaultForm());
          } else {
            await updateProduct(this.editingId, payload);
            this.$message.success("更新商品成功");
          }
          this.dialogVisible = false;
          await this.refreshDataAfterMutation();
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
    beforeProductImageUpload(file) {
      const isImage = ["image/jpeg", "image/png", "image/webp", "image/gif"].includes(file.type) ||
        /\.(jpe?g|png|webp|gif)$/i.test(file.name || "");
      if (!isImage) {
        this.$message.error("商品图片仅支持 JPG、PNG、WEBP、GIF 格式");
        return false;
      }
      if (file.size / 1024 / 1024 > 2) {
        this.$message.error("商品图片大小不能超过 2MB");
        return false;
      }
      return true;
    },
    async handleProductImageUpload(options) {
      try {
        const response = await uploadProductImage(options.file);
        this.form.imageUrl = response.data && response.data.url ? response.data.url : "";
        this.$message.success("商品图片上传成功");
        if (options.onSuccess) {
          options.onSuccess(response);
        }
      } catch (error) {
        if (options.onError) {
          options.onError(error);
        }
      }
    },
    clearProductImage() {
      this.form.imageUrl = "";
    },
    async handleToggleStatus(row) {
      const targetStatus = row.status === 1 ? 0 : 1;
      const actionText = targetStatus === 1 ? "上架" : "下架";
      await this.$confirm(`确认${actionText}商品「${row.productName}」吗？`, "提示", {
        type: "warning"
      });
      await updateProductStatus(row.id, { status: targetStatus });
      this.$message.success(`商品已${actionText}`);
      await this.refreshDataAfterMutation();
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
    },
    buildQueryParams(includePage = true) {
      const params = {};
      if (includePage) {
        params.current = this.queryForm.current;
        params.size = this.queryForm.size;
      }
      ["skuCode", "productName"].forEach((key) => {
        if (this.queryForm[key]) {
          params[key] = this.queryForm[key];
        }
      });
      if (this.queryForm.categoryId !== null && this.queryForm.categoryId !== undefined && this.queryForm.categoryId !== "") {
        params.categoryId = this.queryForm.categoryId;
      }
      if (this.queryForm.status !== null && this.queryForm.status !== undefined && this.queryForm.status !== "") {
        params.status = this.queryForm.status;
      }
      if (this.queryForm.minSalePrice !== null && this.queryForm.minSalePrice !== undefined && this.queryForm.minSalePrice !== "") {
        params.minSalePrice = this.queryForm.minSalePrice;
      }
      if (this.queryForm.maxSalePrice !== null && this.queryForm.maxSalePrice !== undefined && this.queryForm.maxSalePrice !== "") {
        params.maxSalePrice = this.queryForm.maxSalePrice;
      }
      return params;
    },
    async refreshDataAfterMutation() {
      const pageData = await this.fetchData();
      const records = pageData && pageData.records ? pageData.records : [];
      const total = Number(pageData && pageData.total ? pageData.total : 0);
      if (records.length > 0) {
        return;
      }
      if (total > 0 && this.queryForm.current > 1) {
        this.queryForm.current = 1;
        await this.fetchData();
        return;
      }
      if (total === 0 && this.activeFilterCount > 0) {
        this.queryForm = createDefaultQueryForm();
        await this.fetchData();
      }
    },
    validatePriceRange() {
      const min = this.queryForm.minSalePrice;
      const max = this.queryForm.maxSalePrice;
      if (min !== null && min !== undefined && max !== null && max !== undefined && Number(min) > Number(max)) {
        this.$message.warning("最低销售价不能大于最高销售价");
        return false;
      }
      return true;
    },
    resolveProductImageUrl(url) {
      return resolveFileUrl(url);
    },
    productInitial(name) {
      return name ? String(name).slice(0, 1) : "货";
    }
  }
};
</script>

<style scoped>
.product-page-card {
  padding: 20px;
}

.product-filter-panel {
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

.product-filter-form .el-form-item {
  margin: 0;
}

.product-filter-form /deep/ .el-form-item__label {
  padding-bottom: 6px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.product-filter-form /deep/ .el-input,
.product-filter-form /deep/ .el-select,
.product-filter-form /deep/ .el-input-number {
  width: 100%;
}

.product-filter-form /deep/ .el-input__inner {
  height: 38px;
  border-color: #d9e5f1;
  border-radius: 10px;
  background-color: #fff;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}

.product-filter-form /deep/ .el-input__inner:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.12);
}

.price-range-item {
  grid-column: span 2;
}

.price-range {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 28px minmax(0, 1fr);
  gap: 8px;
  align-items: center;
}

.price-range__separator {
  color: #8492a6;
  font-size: 13px;
  text-align: center;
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

.product-image-cell {
  display: inline-grid;
  width: 46px;
  height: 46px;
  place-items: center;
  overflow: hidden;
  border-radius: 12px;
  background: #eef5ff;
  color: #2563eb;
  font-size: 18px;
  font-weight: 800;
}

.product-image-cell img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-image-editor {
  display: flex;
  align-items: center;
  gap: 16px;
}

.product-image-editor__preview {
  position: relative;
  display: grid;
  width: 96px;
  height: 96px;
  place-items: center;
  overflow: hidden;
  border: 1px dashed #c7d7eb;
  border-radius: 18px;
  background: #f5f9ff;
  color: #2563eb;
  cursor: pointer;
  font-size: 30px;
  font-weight: 900;
}

.product-image-editor__preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-image-editor__mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  color: #fff;
  background: rgba(15, 23, 42, 0.48);
  font-size: 13px;
  transition: opacity 0.18s ease;
}

.product-image-editor__preview:hover .product-image-editor__mask {
  opacity: 1;
}

.product-image-editor__meta {
  color: #7b8794;
  font-size: 13px;
  line-height: 1.6;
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
  .product-page-card {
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

  .price-range-item {
    grid-column: span 1;
  }

  .price-range {
    grid-template-columns: 1fr;
  }

  .price-range__separator {
    display: none;
  }
}
</style>
