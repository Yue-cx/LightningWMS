<template>
  <div class="page-container">
    <div class="toolbar">
        <div>
          <h1 class="page-title">采购单</h1>
      </div>
      <div class="toolbar-actions">
        <el-button v-permission="['purchase:order:create']" type="primary" @click="handleCreate">新建采购单</el-button>
      </div>
    </div>

    <section class="summary-grid">
      <div class="summary-card summary-blue summary-card--interactive" role="button" tabindex="0" @click="openSummaryDetail('TOTAL')">
        <div class="summary-label">库存SKU总数</div>
        <div class="summary-value">{{ alertSummary.totalSkuCount || 0 }}</div>
      </div>
      <div class="summary-card summary-yellow summary-card--interactive" role="button" tabindex="0" @click="openSummaryDetail('LOW')">
        <div class="summary-label">低库存商品</div>
        <div class="summary-value">{{ alertSummary.lowStockCount || 0 }}</div>
      </div>
      <div class="summary-card summary-red summary-card--interactive" role="button" tabindex="0" @click="openSummaryDetail('OUT')">
        <div class="summary-label">缺货商品</div>
        <div class="summary-value">{{ alertSummary.outOfStockCount || 0 }}</div>
      </div>
      <div class="summary-card summary-green summary-card--interactive" role="button" tabindex="0" @click="openSummaryDetail('TODAY_INBOUND')">
        <div class="summary-label">今日入库流水</div>
        <div class="summary-value">{{ alertSummary.todayInboundRecordCount || 0 }}</div>
      </div>
    </section>

    <section class="page-card purchase-page-card">
      <div class="purchase-filter-panel">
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
            <el-form :model="queryForm" class="purchase-filter-form" label-position="top" @submit.native.prevent>
              <div class="filter-grid">
                <el-form-item label="采购单号">
                  <el-input
                    v-model="queryForm.orderNo"
                    placeholder="请输入采购单号"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="状态">
                  <el-select v-model="queryForm.status" placeholder="请选择状态" clearable>
                    <el-option
                      v-for="item in purchaseStatusOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="仓库">
                  <el-select v-model="queryForm.warehouseId" placeholder="请选择仓库" clearable>
                    <el-option
                      v-for="item in warehouseOptions"
                      :key="item.id"
                      :label="item.warehouseName"
                      :value="item.id"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="预计到货范围">
                  <el-date-picker
                    v-model="queryForm.expectedArrivalRange"
                    type="daterange"
                    range-separator="至"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                    value-format="yyyy-MM-dd"
                    style="width: 100%"
                  />
                </el-form-item>
                <div class="filter-actions">
                  <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
                  <el-button icon="el-icon-refresh-left" @click="handleReset">重置</el-button>
                  <el-button
                    v-permission="['purchase:order:view']"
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
        <el-table-column prop="orderNo" label="采购单号" min-width="160" />
        <el-table-column prop="expectedArrivalDate" label="预计到货" min-width="120" />
        <el-table-column prop="totalAmount" label="总金额" min-width="100" />
        <el-table-column label="状态" min-width="120">
          <template slot-scope="scope">
            <el-tag :type="purchaseStatusTagMap[scope.row.status] || 'info'" effect="plain">
              {{ scope.row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template slot-scope="scope">
            <el-button v-permission="['purchase:order:update']" type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button
              v-permission="['purchase:order:status']"
              v-if="getNextPurchaseStatus(scope.row.status)"
              type="text"
              size="small"
              @click="handleAdvanceStatus(scope.row)"
            >
              推进到{{ purchaseStatusLabelMap[getNextPurchaseStatus(scope.row.status)] }}
            </el-button>
            <el-button
              v-permission="['purchase:order:inbound']"
              v-if="scope.row.status === 'INBOUNDING'"
              type="text"
              size="small"
              @click="handleOpenInbound(scope.row)"
            >
              确认入库
            </el-button>
            <el-button v-permission="['purchase:order:view']" type="text" size="small" @click="handleViewInbounds(scope.row)">查看入库</el-button>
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
      :title="dialogMode === 'create' ? '新建采购单' : '编辑采购单'"
      :visible.sync="dialogVisible"
      width="900px"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="24">
            <el-form-item label="采购单号">
              <el-input
                v-model="form.orderNo"
                :disabled="true"
                :placeholder="dialogMode === 'create' ? '保存后自动生成采购单号' : '采购单号由系统生成'"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="仓库" prop="warehouseId">
              <el-select v-model="form.warehouseId" placeholder="请选择仓库" style="width: 100%">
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
            <el-form-item label="预计到货" prop="expectedArrivalDate" required>
              <el-date-picker
                v-model="form.expectedArrivalDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择日期"
                :picker-options="expectedArrivalPickerOptions"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="总金额" prop="totalAmount">
              <el-input-number
                v-model="form.totalAmount"
                :min="0"
                :precision="2"
                controls-position="right"
                :disabled="true"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-input :value="purchaseStatusLabelMap[form.status] || '草稿'" disabled />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="采购明细" required>
          <div class="detail-toolbar">
            <div class="detail-title">采购商品与数量</div>
            <el-button v-permission="['purchase:order:create', 'purchase:order:update']" type="primary" plain size="mini" @click="handleAddPurchaseItem">
              新增明细
            </el-button>
          </div>

          <div class="purchase-item-list">
            <article
              v-for="(item, index) in form.itemList"
              :key="`purchase-item-${index}`"
              class="purchase-item-card"
            >
              <div class="purchase-item-card__header">
                <div class="purchase-item-card__title">采购明细 {{ index + 1 }}</div>
                <div class="purchase-item-card__actions">
                  <el-button
                    v-permission="['purchase:order:create', 'purchase:order:update']"
                    type="text"
                    size="small"
                    class="purchase-item-remove"
                    :disabled="form.itemList.length === 1"
                    @click="handleRemovePurchaseItem(index)"
                  >
                    删除
                  </el-button>
                </div>
              </div>

              <div class="purchase-item-card__body">
                <div class="purchase-item-field purchase-item-field--wide">
                  <div class="purchase-item-field__label">采购商品</div>
                  <el-select
                    v-model="item.productId"
                    filterable
                    placeholder="请选择采购商品"
                    style="width: 100%"
                    @change="handlePurchaseProductChange(item)"
                  >
                    <el-option
                      v-for="product in productOptions"
                      :key="product.id"
                      :label="`${product.productName} (${product.skuCode})`"
                      :value="product.id"
                    />
                  </el-select>
                </div>

                <div class="purchase-item-field">
                  <div class="purchase-item-field__label">计划采购量</div>
                  <el-input-number
                    v-model="item.planQty"
                    :min="0.001"
                    :precision="3"
                    controls-position="right"
                    style="width: 100%"
                    @change="syncPurchaseTotals"
                  />
                </div>

                <div class="purchase-item-field">
                  <div class="purchase-item-field__label">采购单价</div>
                  <el-input-number
                    v-model="item.unitPrice"
                    :min="0"
                    :precision="2"
                    controls-position="right"
                    :disabled="true"
                    style="width: 100%"
                  />
                </div>

                <div class="purchase-item-field">
                  <div class="purchase-item-field__label">明细金额</div>
                  <div class="purchase-item-field__stat">¥{{ formatPurchaseItemAmount(item) }}</div>
                </div>

                <div class="purchase-item-field">
                  <div class="purchase-item-field__label">已入库</div>
                  <div class="purchase-item-field__stat">{{ formatSummaryQuantity(item.receivedQty) }}</div>
                </div>

                <div class="purchase-item-field">
                  <div class="purchase-item-field__label">待入库</div>
                  <div class="purchase-item-field__stat purchase-item-field__stat--warning">
                    {{ formatPurchaseRemaining(item) }}
                  </div>
                </div>
              </div>
            </article>
          </div>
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

    <el-dialog
      title="确认采购入库"
      :visible.sync="inboundVisible"
      width="920px"
      @closed="handleInboundClosed"
    >
      <el-form ref="inboundFormRef" :model="inboundForm" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="入库单号" required>
              <el-input v-model="inboundForm.inboundNo" placeholder="请输入入库单号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联采购单">
              <el-input :value="currentPurchase.orderNo || ''" disabled />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="inboundForm.remark" type="textarea" :rows="2" placeholder="请输入入库备注" />
        </el-form-item>
      </el-form>

      <div class="detail-toolbar">
        <div class="detail-title">入库明细</div>
        <div class="detail-actions">
          <div class="inbound-tip-banner">只能选择已绑定当前商品且容量足够的库位；没有合适库位时请先去库位管理新增。</div>
          <el-button type="text" @click="goToLocationPage">前往库位管理</el-button>
          <el-button v-permission="['purchase:order:inbound']" type="primary" plain size="mini" @click="addInboundItem">新增明细</el-button>
        </div>
      </div>

      <el-table :data="inboundForm.itemList" border stripe size="mini">
        <el-table-column label="商品" min-width="230">
          <template slot-scope="scope">
            <el-select
              v-model="scope.row.productId"
              placeholder="请选择商品"
              filterable
              style="width: 100%"
              @change="handleInboundProductChange(scope.row)"
            >
              <el-option
                v-for="item in currentPurchaseProductOptions"
                :key="item.id"
                :label="formatInboundProductOption(item)"
                :value="item.id"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="库位" min-width="180">
          <template slot-scope="scope">
            <el-select
              v-model="scope.row.locationId"
              :disabled="!scope.row.productId"
              placeholder="请选择对应商品库位"
              filterable
              style="width: 100%"
            >
              <el-option
                v-for="item in scope.row.locationOptions"
                :key="item.id"
                :label="formatLocationOption(item)"
                :value="item.id"
              />
            </el-select>
            <div v-if="scope.row.locationHint" class="inbound-hint">
              {{ scope.row.locationHint }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="入库数量" min-width="140">
          <template slot-scope="scope">
            <el-input-number
              v-model="scope.row.inboundQty"
              :min="0.001"
              :step="1"
              :precision="3"
              controls-position="right"
              style="width: 100%"
              @change="handleInboundQtyChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template slot-scope="scope">
            <el-button
              v-permission="['purchase:order:inbound']"
              type="text"
              size="small"
              @click="removeInboundItem(scope.$index)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div slot="footer">
        <el-button @click="inboundVisible = false">取消</el-button>
        <el-button v-permission="['purchase:order:inbound']" type="primary" :loading="inboundSubmitLoading" @click="handleConfirmInbound">
          确认入库
        </el-button>
      </div>
    </el-dialog>

    <el-dialog
      :title="summaryDetailTitle"
      :visible.sync="summaryDetailVisible"
      width="920px"
      @closed="handleSummaryDetailClosed"
    >
      <el-table v-loading="summaryDetailLoading" :data="summaryDetailTableData" border stripe>
        <el-table-column prop="skuCode" label="商品编码" min-width="150" />
        <el-table-column prop="productName" label="商品名称" min-width="180" />
        <el-table-column prop="unit" label="单位" min-width="90" />
        <el-table-column
          v-if="summaryDetailScene === 'TODAY_INBOUND'"
          label="今日入库量"
          min-width="120"
        >
          <template slot-scope="scope">
            {{ formatSummaryQuantity(scope.row.todayInboundQty) }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="summaryDetailScene === 'TODAY_INBOUND'"
          prop="todayInboundRecordCount"
          label="入库次数"
          min-width="100"
        />
        <el-table-column label="可用库存" min-width="120">
          <template slot-scope="scope">
            {{ formatSummaryQuantity(scope.row.qtyAvailable) }}
          </template>
        </el-table-column>
        <el-table-column label="安全库存" min-width="120">
          <template slot-scope="scope">
            {{ formatSummaryQuantity(scope.row.safetyStock) }}
          </template>
        </el-table-column>
        <el-table-column prop="warningText" label="预警状态" min-width="100" />
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :current-page="summaryDetailQueryForm.current"
          :page-size="summaryDetailQueryForm.size"
          :page-sizes="[10, 20, 50]"
          :total="summaryDetailTotal"
          @current-change="handleSummaryDetailCurrentChange"
          @size-change="handleSummaryDetailSizeChange"
        />
      </div>

      <div slot="footer">
        <el-button @click="summaryDetailVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <el-dialog title="入库记录" :visible.sync="inboundRecordsVisible" width="960px">
      <div v-loading="inboundRecordsLoading">
        <div v-if="!inboundRecords.length" class="empty-wrap">
          <el-empty description="当前采购单暂无入库记录" :image-size="100" />
        </div>
        <div v-for="record in inboundRecords" :key="record.id" class="record-card">
          <div class="record-card-header">
            <div>
              <div class="record-card-title">{{ record.inboundNo || "未生成入库单号" }}</div>
            </div>
            <el-tag class="record-status-tag" type="success" effect="dark">
              {{ record.statusText || "-" }}
            </el-tag>
          </div>

          <div class="record-card-body">
            <el-descriptions :column="4" border size="small" class="record-descriptions">
              <el-descriptions-item label="入库单号">{{ record.inboundNo || "-" }}</el-descriptions-item>
              <el-descriptions-item label="操作人">{{ record.operatorName || "-" }}</el-descriptions-item>
              <el-descriptions-item label="入库时间">{{ record.inboundTime || "-" }}</el-descriptions-item>
              <el-descriptions-item label="状态">{{ record.statusText || "-" }}</el-descriptions-item>
              <el-descriptions-item label="备注" :span="4">{{ record.remark || "-" }}</el-descriptions-item>
            </el-descriptions>

            <div class="record-table-title">本次入库明细</div>
            <el-table :data="record.itemList || []" border stripe size="mini" class="record-table">
              <el-table-column prop="productName" label="商品" min-width="180" />
              <el-table-column prop="locationCode" label="库位" min-width="120" />
              <el-table-column prop="inboundQty" label="入库数量" min-width="100" />
            </el-table>
          </div>
        </div>
      </div>
      <div slot="footer">
        <el-button @click="inboundRecordsVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  confirmPurchaseInbound,
  createPurchaseOrder,
  exportPurchaseOrders,
  getPurchaseInboundRecords,
  getPurchaseOrderDetail,
  getPurchaseOrderPage,
  getWarehouseOptions,
  updatePurchaseOrder,
  updatePurchaseOrderStatus
} from "@/api/purchase";
import { getInventoryAlertProducts, getInventoryAlertSummary, getLocationOptions } from "@/api/inventory";
import { getProductOptions } from "@/api/product";
import { downloadBlob } from "@/utils/download";

const purchaseStatusOptions = [
  { value: "DRAFT", label: "草稿" },
  { value: "PENDING_APPROVAL", label: "待审核" },
  { value: "WAIT_ARRIVAL", label: "待到货" },
  { value: "INBOUNDING", label: "入库中" },
  { value: "FINISHED", label: "已完成" },
  { value: "CANCELLED", label: "已取消" }
];

const purchaseStatusLabelMap = purchaseStatusOptions.reduce((accumulator, item) => {
  accumulator[item.value] = item.label;
  return accumulator;
}, {});

const purchaseStatusTagMap = {
  DRAFT: "info",
  PENDING_APPROVAL: "warning",
  WAIT_ARRIVAL: "",
  INBOUNDING: "warning",
  FINISHED: "success",
  CANCELLED: "info"
};

const purchaseStatusFlow = {
  DRAFT: "PENDING_APPROVAL",
  PENDING_APPROVAL: "WAIT_ARRIVAL",
  WAIT_ARRIVAL: "INBOUNDING"
};

const createDefaultForm = () => ({
  orderNo: "",
  warehouseId: null,
  expectedArrivalDate: "",
  totalAmount: 0,
  status: "DRAFT",
  itemList: [],
  remark: ""
});

const createDefaultPurchaseItem = () => ({
  productId: null,
  planQty: 1,
  receivedQty: 0,
  remainingQty: 1,
  unitPrice: 0
});

const createDefaultInboundItem = () => ({
  productId: null,
  locationId: null,
  inboundQty: 1,
  locationOptions: [],
  locationHint: ""
});

const createDefaultInboundForm = () => ({
  inboundNo: "",
  remark: "",
  itemList: [createDefaultInboundItem()]
});

const createDefaultQueryForm = () => ({
  current: 1,
  size: 10,
  orderNo: "",
  status: "",
  warehouseId: null,
  expectedArrivalRange: []
});

const formatDateToLocalText = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

const summarySceneConfigMap = {
  TOTAL: { title: "库存SKU商品明细" },
  LOW: { title: "低库存商品明细" },
  OUT: { title: "缺货商品明细" },
  TODAY_INBOUND: { title: "今日入库商品明细" }
};

export default {
  name: "PurchaseOrderPage",
  computed: {
    expectedArrivalPickerOptions() {
      return {
        disabledDate: (time) => {
          if (this.dialogMode !== "create") {
            return false;
          }
          const today = new Date();
          today.setHours(0, 0, 0, 0);
          return time.getTime() < today.getTime();
        }
      };
    },
    currentPurchaseProductOptions() {
      const itemList = (this.currentPurchase.itemList || []).filter((item) => Number(item.remainingQty || 0) > 0);
      return itemList.map((item) => {
        const product = this.productOptions.find((productOption) => productOption.id === item.productId) || {};
        return {
          id: item.productId,
          productName: item.productName || product.productName || "",
          skuCode: product.skuCode || "",
          unit: item.unit || product.unit || "",
          remainingQty: Number(item.remainingQty || 0)
        };
      });
    },
    activeFilterCount() {
      return [
        this.queryForm.orderNo,
        this.queryForm.status,
        this.queryForm.warehouseId,
        (this.queryForm.expectedArrivalRange || []).join("")
      ].filter((item) => String(item || "").trim()).length;
    }
  },
  data() {
    return {
      loading: false,
      exporting: false,
      submitLoading: false,
      inboundSubmitLoading: false,
      inboundRecordsLoading: false,
      summaryDetailLoading: false,
      dialogVisible: false,
      inboundVisible: false,
      inboundRecordsVisible: false,
      summaryDetailVisible: false,
      filterExpanded: false,
      dialogMode: "create",
      editingId: null,
      createDraft: {
        ...createDefaultForm(),
        itemList: [createDefaultPurchaseItem()]
      },
      total: 0,
      warehouseOptions: [],
      productOptions: [],
      inboundRecords: [],
      currentPurchase: {},
      summaryDetailScene: "",
      summaryDetailTitle: "",
      summaryDetailTotal: 0,
      summaryDetailTableData: [],
      summaryDetailQueryForm: {
        current: 1,
        size: 10
      },
      alertSummary: {
        totalSkuCount: 0,
        lowStockCount: 0,
        outOfStockCount: 0,
        todayInboundRecordCount: 0
      },
      purchaseStatusOptions,
      purchaseStatusLabelMap,
      purchaseStatusTagMap,
      queryForm: createDefaultQueryForm(),
      tableData: [],
      form: {
        ...createDefaultForm(),
        itemList: [createDefaultPurchaseItem()]
      },
      inboundForm: createDefaultInboundForm(),
      rules: {
        warehouseId: [{ required: true, message: "请选择仓库", trigger: "change" }],
        expectedArrivalDate: [{ required: true, message: "请选择预计到货日期", trigger: "change" }]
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
      if (String(this.queryForm.orderNo || "").trim()) {
        params.orderNo = String(this.queryForm.orderNo).trim();
      }
      if (String(this.queryForm.status || "").trim()) {
        params.status = String(this.queryForm.status).trim();
      }
      if (this.queryForm.warehouseId !== null && this.queryForm.warehouseId !== undefined && this.queryForm.warehouseId !== "") {
        params.warehouseId = this.queryForm.warehouseId;
      }
      if (Array.isArray(this.queryForm.expectedArrivalRange) && this.queryForm.expectedArrivalRange.length === 2) {
        params.expectedStartDate = this.queryForm.expectedArrivalRange[0];
        params.expectedEndDate = this.queryForm.expectedArrivalRange[1];
      }
      return params;
    },
    async initializePage() {
      await Promise.all([this.fetchData(), this.fetchOptions(), this.fetchAlertSummary()]);
    },
    async fetchOptions() {
      const [warehouseResponse, productResponse] = await Promise.all([
        getWarehouseOptions(),
        getProductOptions()
      ]);
      this.warehouseOptions = warehouseResponse.data || [];
      this.productOptions = productResponse.data || [];
    },
    async fetchAlertSummary() {
      const response = await getInventoryAlertSummary();
      this.alertSummary = response.data || {};
    },
    async fetchSummaryDetail() {
      if (!this.summaryDetailScene) {
        return;
      }
      this.summaryDetailLoading = true;
      try {
        const response = await getInventoryAlertProducts({
          current: this.summaryDetailQueryForm.current,
          size: this.summaryDetailQueryForm.size,
          scene: this.summaryDetailScene
        });
        const pageData = response.data || {};
        this.summaryDetailTableData = pageData.records || [];
        this.summaryDetailTotal = pageData.total || 0;
      } finally {
        this.summaryDetailLoading = false;
      }
    },
    async fetchData() {
      this.loading = true;
      try {
        const response = await getPurchaseOrderPage(this.buildQueryParams());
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
        const blob = await exportPurchaseOrders(this.buildQueryParams(false));
        downloadBlob(blob, `采购单-${new Date().getTime()}.csv`);
      } finally {
        this.exporting = false;
      }
    },
    async openSummaryDetail(scene) {
      this.summaryDetailScene = scene;
      this.summaryDetailTitle = this.getSummaryDetailTitle(scene);
      this.summaryDetailQueryForm.current = 1;
      this.summaryDetailVisible = true;
      await this.fetchSummaryDetail();
    },
    handleSummaryDetailCurrentChange(current) {
      this.summaryDetailQueryForm.current = current;
      this.fetchSummaryDetail();
    },
    handleSummaryDetailSizeChange(size) {
      this.summaryDetailQueryForm.size = size;
      this.summaryDetailQueryForm.current = 1;
      this.fetchSummaryDetail();
    },
    handleSummaryDetailClosed() {
      this.summaryDetailScene = "";
      this.summaryDetailTitle = "";
      this.summaryDetailTableData = [];
      this.summaryDetailTotal = 0;
      this.summaryDetailQueryForm = {
        current: 1,
        size: 10
      };
    },
    getSummaryDetailTitle(scene) {
      return (summarySceneConfigMap[scene] || {}).title || "商品明细";
    },
    formatSummaryQuantity(value) {
      const numberValue = Number(value || 0);
      return numberValue.toFixed(3).replace(/\.?0+$/, "");
    },
    handleCreate() {
      this.dialogMode = "create";
      this.editingId = null;
      this.createDraft.status = "DRAFT";
      this.resetDialogForm(this.createDraft);
      this.dialogVisible = true;
    },
    async handleEdit(row) {
      if (!["DRAFT", "PENDING_APPROVAL"].includes(row.status)) {
        this.$message.warning("采购单状态为待到货及之后时不可编辑");
        return;
      }
      this.dialogMode = "edit";
      this.editingId = row.id;
      const response = await getPurchaseOrderDetail(row.id);
      this.form = {
        ...createDefaultForm(),
        ...(response.data || {}),
        itemList: ((response.data || {}).itemList || []).map((item) => ({
          productId: item.productId,
          planQty: Number(item.planQty || 0),
          receivedQty: Number(item.receivedQty || 0),
          remainingQty: Number(item.remainingQty || 0),
          unitPrice: Number(item.unitPrice || 0)
        }))
      };
      if (!this.form.itemList.length) {
        this.form.itemList = [createDefaultPurchaseItem()];
      }
      this.form.status = row.status || this.form.status || "DRAFT";
      this.syncPurchaseItemPrices();
      this.syncPurchaseTotals();
      this.dialogVisible = true;
    },
    handleAddPurchaseItem() {
      this.form.itemList.push(createDefaultPurchaseItem());
    },
    handleRemovePurchaseItem(index) {
      if (this.form.itemList.length === 1) {
        this.$message.warning("请至少保留一条采购明细");
        return;
      }
      this.form.itemList.splice(index, 1);
      this.syncPurchaseTotals();
    },
    handlePurchaseProductChange(row) {
      this.applyPurchaseItemPrice(row);
      this.syncPurchaseTotals();
    },
    applyPurchaseItemPrice(row) {
      const product = this.productOptions.find((item) => item.id === row.productId);
      row.unitPrice = Number(product ? product.purchasePrice || 0 : 0);
    },
    syncPurchaseItemPrices() {
      (this.form.itemList || []).forEach((item) => {
        this.applyPurchaseItemPrice(item);
      });
    },
    syncPurchaseTotals() {
      const totalAmount = this.form.itemList.reduce((sum, item) => {
        return sum + Number(item.planQty || 0) * Number(item.unitPrice || 0);
      }, 0);
      this.form.totalAmount = Number(totalAmount.toFixed(2));
    },
    formatPurchaseItemAmount(row) {
      return (Number(row.planQty || 0) * Number(row.unitPrice || 0)).toFixed(2);
    },
    formatPurchaseRemaining(row) {
      const remainingQty = Number(row.receivedQty || 0) > 0
        ? Number(row.remainingQty || 0)
        : Number(row.planQty || 0);
      return remainingQty.toFixed(3).replace(/\.?0+$/, "");
    },
    formatInboundProductOption(item) {
      const suffix = item.unit ? ` ${item.unit}` : "";
      return `${item.productName} (${item.skuCode || "-"}) | 待入库 ${item.remainingQty}${suffix}`;
    },
    async handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        if (this.dialogMode === "create" && this.form.expectedArrivalDate) {
          const todayText = formatDateToLocalText(new Date());
          if (this.form.expectedArrivalDate < todayText) {
            this.$message.warning("新建采购单时，预计到货日期不能早于今天");
            return;
          }
        }
        const invalidItem = this.form.itemList.find(
          (item) => !item.productId || !item.planQty || Number(item.planQty) <= 0
        );
        if (invalidItem) {
          this.$message.warning("请完善采购明细中的商品和数量");
          return;
        }
        const uniqueProductIds = new Set(this.form.itemList.map((item) => item.productId));
        if (uniqueProductIds.size !== this.form.itemList.length) {
          this.$message.warning("同一采购单内不能重复选择相同商品");
          return;
        }
        this.syncPurchaseItemPrices();
        this.syncPurchaseTotals();
        this.submitLoading = true;
        try {
          const payload = {
            ...this.form,
            status: this.dialogMode === "create" ? "DRAFT" : this.form.status,
            totalAmount: Number(this.form.totalAmount || 0),
            itemList: this.form.itemList.map((item) => ({
              productId: item.productId,
              planQty: Number(item.planQty),
              unitPrice: Number(item.unitPrice || 0)
            }))
          };
          if (this.dialogMode === "create") {
            await createPurchaseOrder(payload);
            this.$message.success("新增采购单成功");
            this.createDraft = {
              ...createDefaultForm(),
              itemList: [createDefaultPurchaseItem()]
            };
            this.resetDialogForm(this.createDraft);
          } else {
            await updatePurchaseOrder(this.editingId, payload);
            this.$message.success("更新采购单成功");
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
      this.createDraft = {
        ...createDefaultForm(),
        itemList: [createDefaultPurchaseItem()]
      };
      this.resetDialogForm(this.createDraft);
      this.syncPurchaseTotals();
    },
    getNextPurchaseStatus(status) {
      return purchaseStatusFlow[status] || "";
    },
    async handleAdvanceStatus(row) {
      const nextStatus = this.getNextPurchaseStatus(row.status);
      if (!nextStatus) {
        return;
      }
      try {
        await this.$confirm(
          `确认将采购单「${row.orderNo}」推进到「${purchaseStatusLabelMap[nextStatus]}」吗？`,
          "提示",
          { type: "warning" }
        );
        await updatePurchaseOrderStatus(row.id, { status: nextStatus });
        this.$message.success("采购单状态已更新");
        this.fetchData();
      } catch (error) {
        // User cancelled.
      }
    },
    createInboundNo() {
      const date = new Date();
      const segments = [
        date.getFullYear(),
        String(date.getMonth() + 1).padStart(2, "0"),
        String(date.getDate()).padStart(2, "0"),
        String(date.getHours()).padStart(2, "0"),
        String(date.getMinutes()).padStart(2, "0"),
        String(date.getSeconds()).padStart(2, "0")
      ];
      return `IB${segments.join("")}`;
    },
    addInboundItem() {
      this.inboundForm.itemList.push(createDefaultInboundItem());
    },
    removeInboundItem(index) {
      if (this.inboundForm.itemList.length === 1) {
        this.$message.warning("请至少保留一条入库明细");
        return;
      }
      this.inboundForm.itemList.splice(index, 1);
    },
    async handleOpenInbound(row) {
      const response = await getPurchaseOrderDetail(row.id);
      this.currentPurchase = {
        ...row,
        ...(response.data || {})
      };
      const inboundItems = ((this.currentPurchase.itemList || [])
        .filter((item) => Number(item.remainingQty || 0) > 0)
        .map((item) => ({
          ...createDefaultInboundItem(),
          productId: item.productId,
          inboundQty: Number(item.remainingQty || 0)
        })));
      if (!inboundItems.length) {
        this.$message.warning("当前采购单没有待入库商品明细");
        return;
      }
      this.inboundForm = {
        ...createDefaultInboundForm(),
        inboundNo: this.createInboundNo(),
        itemList: inboundItems
      };
      await Promise.all(this.inboundForm.itemList.map((item) => this.loadInboundLocationOptions(item, true)));
      this.inboundVisible = true;
    },
    formatLocationOption(item) {
      return `${item.locationCode} | ${item.areaCode || "-"} | 剩余 ${item.remainingQty} ${item.capacityUnit || ""}`.trim();
    },
    buildInboundLocationCapacityMap() {
      return this.inboundForm.itemList.reduce((accumulator, item) => {
        const selectedOption = (item.locationOptions || []).find((option) => option.id === item.locationId);
        if (selectedOption) {
          accumulator[item.locationId] = selectedOption;
        }
        return accumulator;
      }, {});
    },
    validateInboundCapacityBeforeSubmit() {
      const inboundQtyMap = this.inboundForm.itemList.reduce((accumulator, item) => {
        if (!item.locationId) {
          return accumulator;
        }
        accumulator[item.locationId] = Number(accumulator[item.locationId] || 0) + Number(item.inboundQty || 0);
        return accumulator;
      }, {});
      const locationMap = this.buildInboundLocationCapacityMap();

      return Object.keys(inboundQtyMap).every((locationId) => {
        const location = locationMap[locationId];
        if (!location) {
          this.$message.warning("存在未重新刷新的库位选项，请重新选择库位后再提交");
          return false;
        }
        if (Number(inboundQtyMap[locationId]) > Number(location.remainingQty || 0)) {
          this.$message.warning(
            `库位「${location.locationCode}」剩余容量不足，当前仅剩 ${location.remainingQty} ${location.capacityUnit || ""}，请先新增对应库位`
          );
          return false;
        }
        return true;
      });
    },
    validateInboundPurchaseQtyBeforeSubmit() {
      const purchaseProductOptions = this.currentPurchaseProductOptions || [];
      const orderRemainingMap = (this.currentPurchase.itemList || []).reduce((accumulator, item) => {
        accumulator[item.productId] = Number(item.remainingQty || 0);
        return accumulator;
      }, {});
      const requestQtyMap = this.inboundForm.itemList.reduce((accumulator, item) => {
        if (!item.productId) {
          return accumulator;
        }
        accumulator[item.productId] = Number(accumulator[item.productId] || 0) + Number(item.inboundQty || 0);
        return accumulator;
      }, {});

      return Object.keys(requestQtyMap).every((productId) => {
        const allowedQty = Number(orderRemainingMap[productId] || 0);
        const requestQty = Number(requestQtyMap[productId] || 0);
        if (allowedQty <= 0) {
          this.$message.warning("入库明细中存在不属于当前采购单的商品");
          return false;
        }
        if (requestQty > allowedQty) {
          const product = purchaseProductOptions.find((item) => String(item.id) === String(productId));
          this.$message.warning(
            `商品「${product ? product.productName : productId}」本次入库数量超过采购剩余数量，当前最多可入库 ${allowedQty}${product && product.unit ? ` ${product.unit}` : ""}`
          );
          return false;
        }
        return true;
      });
    },
    async loadInboundLocationOptions(row, silent = false) {
      const purchaseProductOptions = this.currentPurchaseProductOptions || [];
      const previousLocationId = row.locationId;
      row.locationOptions = [];
      row.locationHint = "";

      if (!this.currentPurchase.warehouseId || !row.productId) {
        row.locationId = null;
        return;
      }

      const matchedProduct = purchaseProductOptions.find((item) => item.id === row.productId);
      if (!matchedProduct) {
        row.locationId = null;
        row.locationHint = "当前商品不属于该采购单，无法入库。";
        if (!silent) {
          this.$message.warning("只能选择当前采购单中的商品执行入库");
        }
        return;
      }

      const response = await getLocationOptions({
        warehouseId: this.currentPurchase.warehouseId,
        productId: row.productId,
        requiredQty: Number(row.inboundQty || 0)
      });
      const records = response.data || [];
      const availableRecords = records.filter((item) => item.capacityEnough);
      row.locationOptions = availableRecords;
      row.locationId = availableRecords.some((item) => item.id === previousLocationId) ? previousLocationId : null;

      if (!records.length) {
        row.locationHint = "当前商品还没有配置对应库位，请先到库位管理新增并绑定商品。";
        if (!silent) {
          this.$message.warning("当前商品未配置对应库位，请先到库位管理新增库位");
        }
        return;
      }

      if (!availableRecords.length) {
        row.locationHint = "现有对应库位容量不足，请新增该商品的库位后再入库。";
        if (!silent) {
          this.$message.warning("对应库位剩余容量不足，请先新增该商品库位");
        }
      }
    },
    handleInboundProductChange(row) {
      this.loadInboundLocationOptions(row);
    },
    handleInboundQtyChange(row) {
      if (!row.productId) {
        return;
      }
      this.loadInboundLocationOptions(row, true);
    },
    goToLocationPage() {
      this.inboundVisible = false;
      this.$router.push("/inventory/location");
    },
    async handleConfirmInbound() {
      if (!this.currentPurchase.id) {
        return;
      }
      if (!this.inboundForm.inboundNo) {
        this.$message.warning("请输入入库单号");
        return;
      }
      const invalidItem = this.inboundForm.itemList.find(
        (item) => !item.productId || !item.locationId || !item.inboundQty || Number(item.inboundQty) <= 0
      );
      if (invalidItem) {
        this.$message.warning("请完善每一条入库明细的商品、库位和数量");
        return;
      }
      if (!this.validateInboundPurchaseQtyBeforeSubmit()) {
        return;
      }
      if (!this.validateInboundCapacityBeforeSubmit()) {
        return;
      }

      this.inboundSubmitLoading = true;
      try {
        await confirmPurchaseInbound(this.currentPurchase.id, {
          inboundNo: this.inboundForm.inboundNo,
          remark: this.inboundForm.remark,
          itemList: this.inboundForm.itemList.map((item) => ({
            productId: item.productId,
            locationId: item.locationId,
            inboundQty: Number(item.inboundQty)
          }))
        });
        this.$message.success("采购入库完成");
        this.inboundVisible = false;
        await Promise.all([this.fetchData(), this.fetchAlertSummary()]);
      } finally {
        this.inboundSubmitLoading = false;
      }
    },
    async handleViewInbounds(row) {
      this.inboundRecordsVisible = true;
      this.inboundRecordsLoading = true;
      try {
        const response = await getPurchaseInboundRecords(row.id);
        this.inboundRecords = response.data || [];
      } finally {
        this.inboundRecordsLoading = false;
      }
    },
    handleDialogClosed() {
      if (this.dialogMode === "create") {
        this.createDraft = {
          ...createDefaultForm(),
          ...this.form,
          itemList: (this.form.itemList || []).map((item) => ({
            ...createDefaultPurchaseItem(),
            ...item
          }))
        };
      } else {
        this.resetDialogForm({
          ...createDefaultForm(),
          itemList: [createDefaultPurchaseItem()]
        });
      }
      this.dialogMode = "create";
      this.editingId = null;
    },
    handleInboundClosed() {
      this.currentPurchase = {};
      this.inboundForm = createDefaultInboundForm();
    },
    resetDialogForm(formData = {
      ...createDefaultForm(),
      itemList: [createDefaultPurchaseItem()]
    }) {
      this.form = {
        ...createDefaultForm(),
        ...formData,
        itemList: (formData.itemList && formData.itemList.length)
          ? formData.itemList.map((item) => ({
              ...createDefaultPurchaseItem(),
              ...item
            }))
          : [createDefaultPurchaseItem()]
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
.summary-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.summary-card {
  padding: 20px;
  border-radius: 16px;
  color: #fff;
}

.summary-card--interactive {
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease, filter 0.18s ease;
}

.summary-card--interactive:hover {
  transform: translateY(-2px);
  box-shadow: 0 16px 28px rgba(15, 23, 42, 0.18);
  filter: saturate(1.04);
}

.summary-blue {
  background: #2457c5;
}

.summary-yellow {
  background: #d69011;
}

.summary-red {
  background: #cf4d35;
}

.summary-green {
  background: #23825b;
}

.summary-label {
  font-size: 14px;
  opacity: 0.92;
}

.summary-value {
  margin-top: 10px;
  font-size: 28px;
  font-weight: 700;
}

.purchase-page-card {
  padding: 20px;
}

.purchase-filter-panel {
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

.purchase-filter-form .el-form-item {
  margin: 0;
}

.purchase-filter-form /deep/ .el-form-item__label {
  padding-bottom: 6px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.purchase-filter-form /deep/ .el-input,
.purchase-filter-form /deep/ .el-select,
.purchase-filter-form /deep/ .el-date-editor {
  width: 100%;
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.detail-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.detail-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.detail-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.purchase-item-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.purchase-item-card {
  padding: 16px;
  border: 1px solid #e5eaf3;
  border-radius: 12px;
  background: #ffffff;
}

.purchase-item-card__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #edf2f7;
}

.purchase-item-card__title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.purchase-item-card__actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.purchase-item-remove {
  padding: 0;
}

.purchase-item-card__body {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px 16px;
}

.purchase-item-field {
  min-width: 0;
}

.purchase-item-field--wide {
  grid-column: 1 / -1;
}

.purchase-item-field__label {
  margin-bottom: 8px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.purchase-item-field__stat {
  display: flex;
  align-items: center;
  min-height: 40px;
  padding: 0 14px;
  border: 1px solid #dfe6ee;
  border-radius: 10px;
  background: #f8fafc;
  color: #303133;
  font-size: 14px;
  font-weight: 500;
}

.purchase-item-field__stat--warning {
  border-color: #f3e2b3;
  background: #fff9eb;
  color: #b26a00;
}

.inbound-tip-banner {
  font-size: 12px;
  color: #64748b;
}

.inbound-hint {
  margin-top: 6px;
  color: #e6a23c;
  font-size: 12px;
  line-height: 1.4;
}

.record-card + .record-card {
  margin-top: 22px;
}

.record-card {
  position: relative;
  overflow: hidden;
  border: 1px solid #d9e3f0;
  border-radius: 20px;
  background:
    linear-gradient(180deg, rgba(248, 251, 255, 0.96), rgba(255, 255, 255, 0.98)),
    linear-gradient(135deg, rgba(36, 87, 197, 0.08), rgba(77, 138, 240, 0.03));
  box-shadow: 0 18px 38px rgba(15, 23, 42, 0.08);
}

.record-card::before {
  content: "";
  position: absolute;
  inset: 0 auto 0 0;
  width: 6px;
  background: linear-gradient(180deg, #2457c5, #4d8af0);
}

.record-card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 22px 14px 28px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.18);
  background: linear-gradient(135deg, rgba(36, 87, 197, 0.08), rgba(255, 255, 255, 0.38));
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

  .purchase-item-card__header {
    align-items: flex-start;
  }

  .purchase-item-card__body {
    grid-template-columns: 1fr;
  }
}

.record-card-title {
  font-size: 22px;
  font-weight: 700;
  color: #0f172a;
  letter-spacing: 0.02em;
}

.record-status-tag {
  margin-top: 2px;
  border: none;
  box-shadow: 0 10px 18px rgba(35, 130, 91, 0.22);
}

.record-card-body {
  padding: 18px 22px 22px 28px;
}

.record-descriptions {
  border-radius: 14px;
  overflow: hidden;
}

.record-table-title {
  margin: 18px 0 10px;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.08em;
  color: #334155;
  text-transform: uppercase;
}

.record-table {
  border-radius: 14px;
  overflow: hidden;
}

.empty-wrap {
  padding: 12px 0;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
