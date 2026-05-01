<template>
  <div class="page-container location-page">
    <section class="page-card hero-shell">
      <div class="hero-grid">
        <div class="hero-copy">
          <h1 class="hero-title">库位管理</h1>
          <div class="hero-desc">
            管理整个仓库的分区与货架。当前为仓库总图，进入分区可查看货架细节，点击任意货架即可追踪存放商品、容量与使用状态。
          </div>
          <div class="hero-actions">
            <el-select
              v-model="selectedWarehouseId"
              class="warehouse-select"
              placeholder="请选择仓库"
              @change="handleWarehouseChange"
            >
              <el-option
                v-for="item in warehouseOptions"
                :key="item.id"
                :label="item.warehouseName"
                :value="item.id"
              />
            </el-select>
            <el-button v-permission="['inventory:location:create']" plain @click="handleOpenAreaDialog">新增分区</el-button>
            <el-button v-permission="['inventory:location:create']" type="primary" @click="handleCreate">
              {{ selectedAreaCode ? "在当前分区新增货架" : "新增货架" }}
            </el-button>
          </div>
        </div>

        <div class="hero-metrics">
          <div class="metric-card metric-blue">
            <span class="metric-label">分区数量</span>
            <strong class="metric-value">{{ locationMap.areaCount || 0 }}</strong>
            <span class="metric-foot">已建立的业务分区</span>
          </div>
          <div class="metric-card metric-green">
            <span class="metric-label">货架总数</span>
            <strong class="metric-value">{{ locationMap.totalLocationCount || 0 }}</strong>
            <span class="metric-foot">当前仓库全部货架</span>
          </div>
          <div class="metric-card metric-amber">
            <span class="metric-label">占用货架</span>
            <strong class="metric-value">{{ locationMap.occupiedLocationCount || 0 }}</strong>
            <span class="metric-foot">已绑定商品并使用中</span>
          </div>
          <div class="metric-card metric-graphite">
            <span class="metric-label">停用货架</span>
            <strong class="metric-value">{{ locationMap.disabledLocationCount || 0 }}</strong>
            <span class="metric-foot">当前不可用货架</span>
          </div>
        </div>
      </div>
    </section>

    <section class="page-card visual-shell">
      <div class="visual-head">
        <div>
          <div class="visual-title">
            {{ locationMap.warehouseName || "未选择仓库" }}
            <span class="visual-subtitle">{{ selectedAreaCode ? ` / ${selectedAreaCode} 货架平面图` : " / 仓库总图" }}</span>
          </div>
          <div class="visual-desc">
            <template v-if="selectedArea">
              当前分区归属 {{ selectedArea.categoryName || "-" }} 分类，共 {{ selectedArea.totalLocationCount }} 个货架。颜色表示货架状态，点击卡片可查看商品详情。
            </template>
            <template v-else>
              点击分区可进入该分区的货架布局视图。
            </template>
          </div>
        </div>
        <div v-if="selectedArea" class="visual-actions">
          <el-button icon="el-icon-arrow-left" @click="handleBackToOverview">返回总图</el-button>
        </div>
      </div>

      <div v-if="areaList.length" class="area-rail">
        <button
          type="button"
          class="area-rail-chip"
          :class="{ 'area-rail-chip-active': !selectedAreaCode }"
          @click="handleBackToOverview"
        >
          <span class="area-rail-name">仓库总图</span>
          <span class="area-rail-meta">{{ locationMap.areaCount || 0 }} 个分区</span>
        </button>
        <button
          v-for="area in areaList"
          :key="area.areaCode"
          type="button"
          class="area-rail-chip"
          :class="{ 'area-rail-chip-active': selectedAreaCode === area.areaCode }"
          @click="handleSelectArea(area.areaCode)"
        >
          <span class="area-rail-name">{{ area.areaCode }}</span>
          <span class="area-rail-meta">{{ area.totalLocationCount }} 架 / {{ area.categoryName || "未配置分类" }}</span>
        </button>
      </div>

      <div class="legend-row">
        <span class="legend-item"><i class="legend-dot legend-idle"></i>空闲货架</span>
        <span class="legend-item"><i class="legend-dot legend-occupied"></i>已占用货架</span>
        <span class="legend-item"><i class="legend-dot legend-disabled"></i>已停用货架</span>
      </div>

      <div class="visual-frame" v-loading="loading">
        <div v-if="!areaList.length" class="empty-wrap">
          <el-empty description="当前仓库还没有分区或货架，请先新增分区并配置货架" :image-size="100" />
        </div>

        <template v-else>
          <div v-if="!selectedArea" class="warehouse-layout">
            <div class="warehouse-map">
              <div
                v-for="(area, index) in areaList"
                :key="area.areaCode"
                class="area-card"
                :class="[`area-tone-${(index % 4) + 1}`]"
                @click="handleSelectArea(area.areaCode)"
              >
                <div class="area-card-head">
                  <div class="area-name">{{ area.areaCode }}</div>
                  <div class="area-enter">进入分区</div>
                </div>
                <div class="area-category">{{ area.categoryName || "未配置分类" }}</div>
                <div class="area-meter">
                  <span
                    class="area-meter-fill"
                    :style="{ width: `${area.totalLocationCount ? Math.min(100, (area.occupiedLocationCount / area.totalLocationCount) * 100) : 0}%` }"
                  ></span>
                </div>
                <div class="area-stats">
                  <div class="area-stat">
                    <span>货架</span>
                    <strong>{{ area.totalLocationCount }}</strong>
                  </div>
                  <div class="area-stat">
                    <span>占用</span>
                    <strong>{{ area.occupiedLocationCount }}</strong>
                  </div>
                  <div class="area-stat">
                    <span>停用</span>
                    <strong>{{ area.disabledLocationCount }}</strong>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div v-else class="area-layout">
            <div class="area-banner">
              <div>
                <div class="area-banner-title">{{ selectedArea.areaCode }}</div>
                <div class="area-banner-meta">{{ selectedArea.categoryName || "未配置分类" }}</div>
              </div>
              <div class="area-banner-stats">
                <span>货架 {{ selectedArea.totalLocationCount }}</span>
                <span>占用 {{ selectedArea.occupiedLocationCount }}</span>
                <span>停用 {{ selectedArea.disabledLocationCount }}</span>
              </div>
            </div>

            <div class="shelf-grid">
              <button
                v-for="shelf in selectedArea.shelfList"
                :key="shelf.id"
                type="button"
                class="shelf-tile"
                :class="getShelfTileClass(shelf)"
                @click="handleShelfClick(shelf)"
              >
                <div class="shelf-topline">
                  <span class="shelf-badge">{{ locationTypeLabelMap[shelf.locationType] || shelf.locationType || "货架" }}</span>
                  <span class="shelf-status">{{ shelf.statusText || "-" }}</span>
                </div>
                <div class="shelf-code">{{ shelf.locationCode }}</div>
                <div class="shelf-product">{{ shelf.productName || "未绑定商品" }}</div>
                <div class="shelf-qty">
                  {{ formatQty(shelf.usedQty, shelf.capacityUnit) }} / {{ formatQty(shelf.capacityQty, shelf.capacityUnit) }}
                </div>
              </button>
            </div>
          </div>
        </template>
      </div>
    </section>

    <el-dialog
      title="货架详情"
      :visible.sync="shelfDetailVisible"
      width="760px"
      @closed="handleShelfDetailClosed"
    >
      <div v-loading="shelfDetailLoading">
        <el-descriptions v-if="currentShelfDetail.id" :column="2" border>
          <el-descriptions-item label="仓库">{{ currentShelfDetail.warehouseName || "-" }}</el-descriptions-item>
          <el-descriptions-item label="分区">{{ currentShelfDetail.areaCode || "-" }}</el-descriptions-item>
          <el-descriptions-item label="货架编码">{{ currentShelfDetail.locationCode || "-" }}</el-descriptions-item>
          <el-descriptions-item label="货架类型">{{ locationTypeLabelMap[currentShelfDetail.locationType] || currentShelfDetail.locationType || "-" }}</el-descriptions-item>
          <el-descriptions-item label="存放商品">{{ currentShelfDetail.productName || "-" }}</el-descriptions-item>
          <el-descriptions-item label="货物分类">{{ currentShelfDetail.categoryName || "-" }}</el-descriptions-item>
          <el-descriptions-item label="货架容量">{{ formatQty(currentShelfDetail.capacityQty, currentShelfDetail.capacityUnit) }}</el-descriptions-item>
          <el-descriptions-item label="已用容量">{{ formatQty(currentShelfDetail.usedQty, currentShelfDetail.capacityUnit) }}</el-descriptions-item>
          <el-descriptions-item label="剩余容量">{{ formatQty(currentShelfDetail.remainingQty, currentShelfDetail.capacityUnit) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusTagMap[currentShelfStatusText] || 'info'" effect="plain">
              {{ currentShelfStatusText }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ currentShelfDetail.remark || "-" }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <div slot="footer">
        <el-button @click="shelfDetailVisible = false">关闭</el-button>
        <el-button
          v-permission="['inventory:location:update']"
          type="primary"
          plain
          :disabled="!currentShelfDetail.id"
          @click="handleEdit(currentShelfDetail)"
        >
          编辑货架
        </el-button>
        <el-button
          v-permission="['inventory:location:status']"
          :disabled="!currentShelfDetail.id || !canToggleCurrentShelfStatus"
          type="warning"
          plain
          @click="handleToggleStatus(currentShelfDetail)"
        >
          {{ currentShelfDetail.status === "DISABLED" ? "启用货架" : "停用货架" }}
        </el-button>
      </div>
    </el-dialog>

    <el-dialog
      title="新增分区"
      :visible.sync="areaDialogVisible"
      width="620px"
      @closed="handleAreaDialogClosed"
    >
      <el-form ref="areaFormRef" :model="areaForm" :rules="areaRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="仓库" prop="warehouseId">
              <el-select v-model="areaForm.warehouseId" placeholder="请选择仓库" style="width: 100%">
                <el-option
                  v-for="item in warehouseOptions"
                  :key="item.id"
                  :label="item.warehouseName"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="分区名称" prop="areaCode">
              <el-input v-model="areaForm.areaCode" placeholder="如 生鲜区 / 水果区 / 食品区" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分区分类" prop="categoryId">
              <el-select v-model="areaForm.categoryId" placeholder="请选择货物分类" style="width: 100%">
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

        <el-form-item label="备注">
          <el-input v-model="areaForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="handleAreaCancel">取消</el-button>
        <el-button @click="handleAreaFormReset">重置</el-button>
        <el-button type="primary" :loading="areaSubmitLoading" @click="handleCreateArea">保存分区</el-button>
      </div>
    </el-dialog>

    <el-dialog
      :title="dialogMode === 'create' ? '新增货架' : '编辑货架'"
      :visible.sync="dialogVisible"
      width="760px"
      @closed="handleDialogClosed"
    >
      <el-alert
        v-if="dialogMode === 'edit' && hasLocationStock"
        title="当前货架已有库存，只允许调整编码和备注，不能变更仓库、分区、绑定商品、停用货架，也不能把容量改小于已用容量。"
        type="warning"
        :closable="false"
        show-icon
        style="margin-bottom: 16px"
      />

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="仓库" prop="warehouseId">
              <el-select
                v-model="form.warehouseId"
                :disabled="dialogMode === 'edit' && hasLocationStock"
                placeholder="请选择仓库"
                style="width: 100%"
                @change="handleFormWarehouseChange"
              >
                <el-option
                  v-for="item in warehouseOptions"
                  :key="item.id"
                  :label="item.warehouseName"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="货架编码" prop="locationCode">
              <el-input v-model="form.locationCode" placeholder="如 SF-01-03" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="分区" prop="areaId">
              <el-select
                v-model="form.areaId"
                :disabled="dialogMode === 'edit' && hasLocationStock"
                placeholder="请选择分区"
                style="width: 100%"
                @change="handleAreaChange"
              >
                <el-option
                  v-for="item in formAreaOptions"
                  :key="item.id"
                  :label="item.areaCode"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分区分类">
              <el-input :value="selectedAreaOption.categoryName || '-'" disabled />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="货架类型" prop="locationType">
              <el-select v-model="form.locationType" placeholder="请选择货架类型" style="width: 100%">
                <el-option
                  v-for="item in locationTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="绑定商品" prop="productId">
              <el-select
                v-model="form.productId"
                :disabled="dialogMode === 'edit' && hasLocationStock"
                filterable
                placeholder="请选择商品"
                style="width: 100%"
                @change="handleProductChange"
              >
                <el-option
                  v-for="item in filteredProductOptions"
                  :key="item.id"
                  :label="`${item.productName} (${item.skuCode})`"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="货物分类">
              <el-input :value="selectedProduct.categoryName || '-'" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="货架容量" prop="capacityQty">
              <el-input-number
                v-model="form.capacityQty"
                :min="capacityMin"
                :precision="3"
                controls-position="right"
                style="width: 100%"
              />
              <div v-if="dialogMode === 'edit' && hasLocationStock" class="field-hint">
                当前已用容量 {{ formatQty(form.usedQty, form.capacityUnit) }}，货架容量不能低于该数值。
              </div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="容量单位" prop="capacityUnit">
              <el-input v-model="form.capacityUnit" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio label="IDLE">启用</el-radio>
                <el-radio :disabled="dialogMode === 'edit' && hasLocationStock" label="DISABLED">停用</el-radio>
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
  createArea,
  createLocation,
  getAreaOptions,
  getLocationDetail,
  getLocationMap,
  updateLocation,
  updateLocationStatus
} from "@/api/inventory";
import { getCategoryOptions, getProductOptions } from "@/api/product";
import { getWarehouseOptions } from "@/api/purchase";

const locationTypeOptions = [
  { value: "PICK", label: "拣选位" },
  { value: "STORAGE", label: "存储位" },
  { value: "TEMP", label: "暂存位" }
];

const locationTypeLabelMap = locationTypeOptions.reduce((accumulator, item) => {
  accumulator[item.value] = item.label;
  return accumulator;
}, {});

const statusTagMap = {
  空闲: "success",
  已占用: "warning",
  已停用: "info"
};

const createDefaultForm = () => ({
  warehouseId: null,
  locationCode: "",
  areaId: null,
  locationType: "STORAGE",
  productId: null,
  capacityQty: 1,
  capacityUnit: "",
  status: "IDLE",
  remark: ""
});

const createDefaultAreaForm = () => ({
  warehouseId: null,
  areaCode: "",
  categoryId: null,
  remark: ""
});

const createDefaultMap = () => ({
  warehouseId: null,
  warehouseName: "",
  areaCount: 0,
  totalLocationCount: 0,
  occupiedLocationCount: 0,
  disabledLocationCount: 0,
  areaList: []
});

export default {
  name: "InventoryLocationPage",
  data() {
    return {
      loading: false,
      submitLoading: false,
      areaSubmitLoading: false,
      shelfDetailLoading: false,
      dialogVisible: false,
      areaDialogVisible: false,
      shelfDetailVisible: false,
      dialogMode: "create",
      editingId: null,
      createDraft: createDefaultForm(),
      createAreaDraft: createDefaultAreaForm(),
      selectedWarehouseId: null,
      selectedAreaCode: "",
      warehouseOptions: [],
      productOptions: [],
      categoryOptions: [],
      pageAreaOptions: [],
      formAreaOptions: [],
      locationMap: createDefaultMap(),
      currentShelfDetail: {},
      areaForm: createDefaultAreaForm(),
      form: createDefaultForm(),
      locationTypeOptions,
      locationTypeLabelMap,
      statusTagMap,
      rules: {
        warehouseId: [{ required: true, message: "请选择仓库", trigger: "change" }],
        locationCode: [{ required: true, message: "请输入货架编码", trigger: "blur" }],
        areaId: [{ required: true, message: "请选择分区", trigger: "change" }],
        locationType: [{ required: true, message: "请选择货架类型", trigger: "change" }],
        productId: [{ required: true, message: "请选择绑定商品", trigger: "change" }],
        capacityQty: [{ required: true, message: "请输入货架容量", trigger: "change" }],
        capacityUnit: [{ required: true, message: "请先选择商品", trigger: "change" }],
        status: [{ required: true, message: "请选择状态", trigger: "change" }]
      },
      areaRules: {
        warehouseId: [{ required: true, message: "请选择仓库", trigger: "change" }],
        areaCode: [{ required: true, message: "请输入分区名称", trigger: "blur" }],
        categoryId: [{ required: true, message: "请选择分区分类", trigger: "change" }]
      }
    };
  },
  computed: {
    areaList() {
      return this.locationMap.areaList || [];
    },
    selectedArea() {
      return this.areaList.find((item) => item.areaCode === this.selectedAreaCode) || null;
    },
    selectedAreaOption() {
      return this.formAreaOptions.find((item) => item.id === this.form.areaId) || {};
    },
    selectedProduct() {
      return this.productOptions.find((item) => item.id === this.form.productId) || {};
    },
    filteredProductOptions() {
      if (!this.selectedAreaOption.categoryId) {
        return this.productOptions;
      }
      return this.productOptions.filter((item) => item.categoryId === this.selectedAreaOption.categoryId);
    },
    hasLocationStock() {
      return Number(this.form.usedQty || 0) > 0;
    },
    capacityMin() {
      if (this.dialogMode === "edit" && this.hasLocationStock) {
        return Number(this.form.usedQty || 0.001);
      }
      return 0.001;
    },
    currentShelfStatusText() {
      if (!this.currentShelfDetail || !this.currentShelfDetail.status) {
        return "-";
      }
      if (this.currentShelfDetail.status === "DISABLED") {
        return "已停用";
      }
      return Number(this.currentShelfDetail.usedQty || 0) > 0 ? "已占用" : "空闲";
    },
    canToggleCurrentShelfStatus() {
      if (!this.currentShelfDetail.id) {
        return false;
      }
      if (this.currentShelfDetail.status === "DISABLED") {
        return true;
      }
      return Number(this.currentShelfDetail.usedQty || 0) <= 0;
    }
  },
  created() {
    this.initializePage();
  },
  methods: {
    async initializePage() {
      await this.fetchOptions();
      if (!this.selectedWarehouseId && this.warehouseOptions.length) {
        this.selectedWarehouseId = this.warehouseOptions[0].id;
      }
      await this.loadPageAreaOptions(this.selectedWarehouseId);
      await this.fetchLocationMap();
    },
    async fetchOptions() {
      const [warehouseResponse, productResponse, categoryResponse] = await Promise.all([
        getWarehouseOptions(),
        getProductOptions(),
        getCategoryOptions()
      ]);
      this.warehouseOptions = warehouseResponse.data || [];
      this.productOptions = productResponse.data || [];
      this.categoryOptions = categoryResponse.data || [];
    },
    async loadPageAreaOptions(warehouseId) {
      const response = await getAreaOptions({ warehouseId });
      this.pageAreaOptions = response.data || [];
    },
    async loadFormAreaOptions(warehouseId) {
      if (!warehouseId) {
        this.formAreaOptions = [];
        return;
      }
      const response = await getAreaOptions({ warehouseId });
      this.formAreaOptions = response.data || [];
    },
    async fetchLocationMap() {
      if (!this.selectedWarehouseId && this.warehouseOptions.length) {
        this.selectedWarehouseId = this.warehouseOptions[0].id;
      }
      this.loading = true;
      try {
        const response = await getLocationMap({ warehouseId: this.selectedWarehouseId });
        this.locationMap = response.data || createDefaultMap();
        if (this.selectedAreaCode && !this.areaList.some((item) => item.areaCode === this.selectedAreaCode)) {
          this.selectedAreaCode = "";
        }
      } finally {
        this.loading = false;
      }
    },
    async handleWarehouseChange() {
      this.selectedAreaCode = "";
      this.currentShelfDetail = {};
      await this.loadPageAreaOptions(this.selectedWarehouseId);
      await this.fetchLocationMap();
    },
    handleSelectArea(areaCode) {
      this.selectedAreaCode = areaCode;
    },
    handleBackToOverview() {
      this.selectedAreaCode = "";
    },
    formatQty(value, unit) {
      const amount = Number(value || 0);
      return `${amount}${unit || ""}`;
    },
    getShelfTileClass(shelf) {
      if (shelf.status === "DISABLED") {
        return "shelf-disabled";
      }
      if (Number(shelf.usedQty || 0) > 0) {
        return "shelf-occupied";
      }
      return "shelf-idle";
    },
    handleOpenAreaDialog() {
      this.resetAreaDialogForm({
        ...createDefaultAreaForm(),
        ...this.createAreaDraft,
        warehouseId: this.createAreaDraft.warehouseId || this.selectedWarehouseId || null
      });
      this.areaDialogVisible = true;
    },
    async handleCreateArea() {
      this.$refs.areaFormRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        this.areaSubmitLoading = true;
        try {
          const createdAreaPayload = {
            ...this.areaForm
          };
          await createArea(createdAreaPayload);
          this.$message.success("新增分区成功");
          if (createdAreaPayload.warehouseId === this.selectedWarehouseId) {
            await this.loadPageAreaOptions(this.selectedWarehouseId);
            await this.fetchLocationMap();
          }
          if (this.form.warehouseId === createdAreaPayload.warehouseId) {
            await this.loadFormAreaOptions(this.form.warehouseId);
            const createdArea = this.formAreaOptions.find((item) => item.areaCode === createdAreaPayload.areaCode);
            if (createdArea && this.dialogVisible) {
              this.form.areaId = createdArea.id;
              this.handleAreaChange(createdArea.id);
            }
          }
          this.createAreaDraft = createDefaultAreaForm();
          this.resetAreaDialogForm(createDefaultAreaForm());
          this.areaDialogVisible = false;
        } finally {
          this.areaSubmitLoading = false;
        }
      });
    },
    handleAreaCancel() {
      this.areaDialogVisible = false;
    },
    handleAreaFormReset() {
      this.createAreaDraft = createDefaultAreaForm();
      this.resetAreaDialogForm({
        ...createDefaultAreaForm(),
        warehouseId: this.selectedWarehouseId || null
      });
    },
    handleAreaDialogClosed() {
      this.createAreaDraft = {
        ...createDefaultAreaForm(),
        ...this.areaForm
      };
      if (this.$refs.areaFormRef) {
        this.$refs.areaFormRef.clearValidate();
      }
    },
    async handleCreate() {
      this.dialogMode = "create";
      this.editingId = null;
      this.resetDialogForm({
        ...createDefaultForm(),
        ...this.createDraft,
        warehouseId: this.createDraft.warehouseId || this.selectedWarehouseId || null
      });
      await this.loadFormAreaOptions(this.form.warehouseId);
      const selectedAreaOption = this.pageAreaOptions.find((item) => item.areaCode === this.selectedAreaCode);
      if (selectedAreaOption && !this.form.areaId) {
        this.form.areaId = selectedAreaOption.id;
      }
      this.dialogVisible = true;
    },
    async handleEdit(row) {
      this.shelfDetailVisible = false;
      this.dialogMode = "edit";
      this.editingId = row.id;
      const response = await getLocationDetail(row.id);
      this.form = {
        ...createDefaultForm(),
        ...(response.data || {})
      };
      await this.loadFormAreaOptions(this.form.warehouseId);
      this.handleProductChange(this.form.productId);
      this.dialogVisible = true;
    },
    async handleShelfClick(shelf) {
      this.shelfDetailVisible = true;
      this.shelfDetailLoading = true;
      try {
        const response = await getLocationDetail(shelf.id);
        this.currentShelfDetail = response.data || {};
      } finally {
        this.shelfDetailLoading = false;
      }
    },
    handleShelfDetailClosed() {
      this.currentShelfDetail = {};
    },
    async handleFormWarehouseChange(warehouseId) {
      this.form.areaId = null;
      this.form.productId = null;
      this.form.capacityUnit = "";
      await this.loadFormAreaOptions(warehouseId);
    },
    handleAreaChange(areaId) {
      const areaOption = this.formAreaOptions.find((item) => item.id === areaId);
      if (!areaOption) {
        this.form.productId = null;
        this.form.capacityUnit = "";
        return;
      }
      if (this.form.productId) {
        const selectedProduct = this.productOptions.find((item) => item.id === this.form.productId);
        if (selectedProduct && selectedProduct.categoryId !== areaOption.categoryId) {
          this.form.productId = null;
          this.form.capacityUnit = "";
        }
      }
    },
    handleProductChange(productId) {
      const product = this.productOptions.find((item) => item.id === productId);
      this.form.capacityUnit = product ? product.unit || "" : "";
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
            capacityQty: Number(this.form.capacityQty || 0)
          };
          if (this.dialogMode === "create") {
            await createLocation(payload);
            this.$message.success("新增货架成功");
            this.createDraft = createDefaultForm();
            this.resetDialogForm(createDefaultForm());
          } else {
            await updateLocation(this.editingId, payload);
            this.$message.success("更新货架成功");
          }
          this.dialogVisible = false;
          await this.fetchLocationMap();
          if (this.shelfDetailVisible && this.currentShelfDetail.id) {
            await this.handleShelfClick({ id: this.currentShelfDetail.id });
          }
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
      this.resetDialogForm({
        ...createDefaultForm(),
        warehouseId: this.selectedWarehouseId || null
      });
      this.loadFormAreaOptions(this.form.warehouseId);
    },
    async handleToggleStatus(row) {
      const nextStatus = row.status === "DISABLED" ? "IDLE" : "DISABLED";
      const actionText = nextStatus === "IDLE" ? "启用" : "停用";
      try {
        await this.$confirm(`确认${actionText}货架「${row.locationCode}」吗？`, "提示", {
          type: "warning"
        });
        await updateLocationStatus(row.id, { status: nextStatus });
        this.$message.success(`货架已${actionText}`);
        await this.fetchLocationMap();
        if (this.shelfDetailVisible && this.currentShelfDetail.id === row.id) {
          await this.handleShelfClick({ id: row.id });
        }
      } catch (error) {
        // User cancelled or backend rejected.
      }
    },
    handleDialogClosed() {
      if (this.dialogMode === "create") {
        this.createDraft = {
          ...createDefaultForm(),
          ...this.form
        };
      } else {
        this.resetDialogForm(createDefaultForm());
        this.formAreaOptions = [];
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
    resetAreaDialogForm(formData = createDefaultAreaForm()) {
      this.areaForm = {
        ...createDefaultAreaForm(),
        ...formData
      };
      this.$nextTick(() => {
        if (this.$refs.areaFormRef) {
          this.$refs.areaFormRef.clearValidate();
        }
      });
    }
  }
};
</script>

<style scoped>
.location-page {
  --steel-900: #0f2535;
  --steel-800: #18364d;
  --steel-700: #264b67;
  --steel-200: #d7e2ea;
  --paper: #f3f6f8;
  --signal-amber: #f1a43a;
  --signal-green: #46a37b;
  --signal-red: #d16a57;
  --signal-blue: #5f8fff;
}

.hero-shell {
  position: relative;
  overflow: hidden;
  margin-bottom: 20px;
  padding: 28px;
  border: none;
  border-radius: 28px;
  background:
    radial-gradient(circle at top right, rgba(241, 164, 58, 0.22), transparent 28%),
    radial-gradient(circle at left center, rgba(95, 143, 255, 0.18), transparent 32%),
    linear-gradient(135deg, var(--steel-900), var(--steel-800) 58%, #325776);
  color: #f8fbfd;
  box-shadow: 0 22px 48px rgba(15, 37, 53, 0.24);
}

.hero-shell::after {
  content: "";
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.06) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.06) 1px, transparent 1px);
  background-size: 28px 28px;
  opacity: 0.22;
  pointer-events: none;
}

.hero-grid {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(320px, 420px);
  gap: 24px;
  align-items: stretch;
}

.hero-copy {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 240px;
}

.hero-eyebrow {
  font-family: "Consolas", "Courier New", monospace;
  font-size: 12px;
  letter-spacing: 0.28em;
  color: rgba(255, 255, 255, 0.72);
}

.hero-title {
  margin: 14px 0 0;
  font-size: 42px;
  line-height: 1.05;
  font-weight: 800;
  color: #fffaf0;
}

.hero-desc {
  margin-top: 18px;
  max-width: 720px;
  line-height: 1.75;
  color: rgba(248, 251, 253, 0.78);
  font-size: 15px;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 26px;
}

.warehouse-select {
  width: 240px;
}

.hero-metrics {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.metric-card {
  position: relative;
  padding: 18px 18px 16px;
  border-radius: 22px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(10px);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.08);
}

.metric-card::before {
  content: "";
  position: absolute;
  top: 16px;
  right: 16px;
  width: 10px;
  height: 10px;
  border-radius: 999px;
}

.metric-blue::before {
  background: var(--signal-blue);
}

.metric-green::before {
  background: var(--signal-green);
}

.metric-amber::before {
  background: var(--signal-amber);
}

.metric-graphite::before {
  background: #b7c4cf;
}

.metric-label {
  display: block;
  color: rgba(248, 251, 253, 0.72);
  font-size: 13px;
}

.metric-value {
  display: block;
  margin-top: 10px;
  font-size: 32px;
  line-height: 1;
  font-weight: 800;
  color: #ffffff;
}

.metric-foot {
  display: block;
  margin-top: 10px;
  font-size: 12px;
  color: rgba(248, 251, 253, 0.62);
}

.visual-shell {
  padding: 24px;
  border-radius: 28px;
  border: 1px solid var(--steel-200);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.82), rgba(241, 246, 248, 0.96)),
    linear-gradient(135deg, #eef4f8, #f9fbfc);
  box-shadow: 0 20px 42px rgba(30, 52, 73, 0.08);
}

.visual-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.visual-title {
  font-size: 26px;
  font-weight: 800;
  color: var(--steel-900);
}

.visual-subtitle {
  font-family: "Consolas", "Courier New", monospace;
  font-size: 13px;
  letter-spacing: 0.08em;
  color: #7b8ea1;
}

.visual-desc {
  margin-top: 8px;
  color: #63758a;
  font-size: 14px;
  line-height: 1.7;
}

.visual-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.area-rail {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 18px;
}

.area-rail-chip {
  display: inline-flex;
  flex-direction: column;
  gap: 2px;
  padding: 12px 16px;
  border: 1px solid #d9e3ea;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.76);
  color: var(--steel-800);
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.area-rail-chip:hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 24px rgba(25, 52, 74, 0.08);
}

.area-rail-chip-active {
  border-color: rgba(47, 95, 157, 0.45);
  background: linear-gradient(135deg, #1b3d61, #345d8a);
  color: #f6fbff;
}

.area-rail-name {
  font-weight: 700;
  font-size: 14px;
}

.area-rail-meta {
  font-size: 12px;
  opacity: 0.76;
}

.legend-row {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  margin-bottom: 20px;
  padding: 14px 16px;
  border-radius: 18px;
  background: linear-gradient(135deg, #f8fbfd, #ebf1f5);
  border: 1px solid #dde7ee;
}

.legend-item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #55697e;
  font-size: 13px;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 999px;
}

.legend-idle {
  background: var(--signal-green);
}

.legend-occupied {
  background: var(--signal-amber);
}

.legend-disabled {
  background: #aeb8c5;
}

.visual-frame {
  position: relative;
  min-height: 460px;
  padding: 10px 4px 4px;
  border-radius: 24px;
  background:
    linear-gradient(rgba(24, 54, 77, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(24, 54, 77, 0.03) 1px, transparent 1px);
  background-size: 22px 22px;
}

.empty-wrap {
  padding: 60px 0 42px;
}

.warehouse-layout,
.area-layout {
  min-height: 420px;
}

.warehouse-map {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 18px;
  padding: 8px 0;
}

.area-card {
  position: relative;
  overflow: hidden;
  border-radius: 26px;
  padding: 20px;
  text-align: left;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  box-shadow: 0 18px 34px rgba(27, 54, 93, 0.1);
}

.area-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 24px 40px rgba(27, 54, 93, 0.14);
}

.area-card::after {
  content: "";
  position: absolute;
  inset: auto -10% -35% auto;
  width: 140px;
  height: 140px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  filter: blur(4px);
}

.area-tone-1 {
  background: linear-gradient(135deg, #eff6ff, #dce9ff);
}

.area-tone-2 {
  background: linear-gradient(135deg, #edf8f3, #d9f0e4);
}

.area-tone-3 {
  background: linear-gradient(135deg, #fff6e8, #ffe5c4);
}

.area-tone-4 {
  background: linear-gradient(135deg, #f4efff, #e6ddff);
}

.area-card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.area-name {
  font-size: 24px;
  font-weight: 800;
  color: #1d3348;
}

.area-enter {
  font-family: "Consolas", "Courier New", monospace;
  font-size: 12px;
  color: #45638b;
}

.area-category {
  margin-top: 10px;
  color: #66788d;
  min-height: 22px;
  font-size: 14px;
}

.area-meter {
  height: 8px;
  margin-top: 16px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.58);
  overflow: hidden;
}

.area-meter-fill {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #1f4e74, #f1a43a);
}

.area-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-top: 18px;
}

.area-stat {
  position: relative;
  z-index: 1;
  padding: 11px 12px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.7);
}

.area-stat span {
  display: block;
  font-size: 12px;
  color: #6a7a8e;
}

.area-stat strong {
  display: block;
  margin-top: 6px;
  font-size: 20px;
  color: #203145;
}

.area-banner {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
  padding: 18px 22px;
  border-radius: 22px;
  background:
    radial-gradient(circle at right top, rgba(241, 164, 58, 0.25), transparent 30%),
    linear-gradient(135deg, #183a67, #2f5f9d);
  color: #fff;
  box-shadow: 0 16px 30px rgba(24, 58, 103, 0.22);
}

.area-banner-title {
  font-size: 28px;
  font-weight: 800;
}

.area-banner-meta {
  margin-top: 6px;
  font-size: 14px;
  opacity: 0.86;
}

.area-banner-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  font-size: 13px;
}

.area-banner-stats span {
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
}

.shelf-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.shelf-tile {
  position: relative;
  min-height: 168px;
  padding: 16px;
  border: 1px solid transparent;
  border-radius: 22px;
  text-align: left;
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
  box-shadow: 0 12px 24px rgba(28, 52, 74, 0.08);
}

.shelf-tile:hover {
  transform: translateY(-2px);
  box-shadow: 0 18px 30px rgba(28, 52, 74, 0.12);
}

.shelf-idle {
  background: linear-gradient(135deg, #eef9f1, #d9f3e0);
  border-color: #b8e1c7;
}

.shelf-occupied {
  background: linear-gradient(135deg, #fff4df, #ffe7bc);
  border-color: #f1cf83;
}

.shelf-disabled {
  background: linear-gradient(135deg, #f1f4f8, #e1e7ef);
  border-color: #c7d0db;
}

.shelf-topline {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.shelf-badge {
  display: inline-flex;
  align-items: center;
  padding: 5px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.58);
  font-size: 12px;
  color: #355370;
}

.shelf-status {
  font-size: 12px;
  color: #6b7c8f;
}

.shelf-code {
  margin-top: 18px;
  font-size: 22px;
  font-weight: 800;
  color: #24384d;
}

.shelf-product {
  margin-top: 10px;
  min-height: 42px;
  color: #42566c;
  line-height: 1.45;
}

.shelf-qty {
  position: absolute;
  left: 16px;
  right: 16px;
  bottom: 16px;
  padding-top: 10px;
  border-top: 1px dashed rgba(53, 83, 112, 0.24);
  font-size: 12px;
  color: #2f455e;
}

.field-hint {
  margin-top: 6px;
  color: #909399;
  font-size: 12px;
  line-height: 1.4;
}

@media (max-width: 1200px) {
  .hero-grid {
    grid-template-columns: 1fr;
  }

  .hero-metrics {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .hero-shell,
  .visual-shell {
    padding: 20px;
    border-radius: 22px;
  }

  .hero-title {
    font-size: 34px;
  }

  .hero-actions {
    flex-direction: column;
    align-items: stretch;
  }

  .warehouse-select {
    width: 100%;
  }

  .hero-metrics,
  .warehouse-map,
  .shelf-grid {
    grid-template-columns: 1fr;
  }

  .visual-head {
    flex-direction: column;
  }
}
</style>
