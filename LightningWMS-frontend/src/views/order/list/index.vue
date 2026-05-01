<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">订单列表</h1>
      </div>
      <div class="toolbar-actions">
<!--        <el-button v-permission="['order:list:create']" type="primary" @click="handleCreate">手工录入</el-button>-->
<!--        <el-button v-permission="['order:list:create']">Excel 导入</el-button>-->
      </div>
    </div>

    <section class="page-card order-page-card">
      <div class="order-filter-panel">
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
            <el-form :model="queryForm" class="order-filter-form" label-position="top" @submit.native.prevent>
              <div class="filter-grid">
                <el-form-item label="订单号">
                  <el-input
                    v-model="queryForm.orderNo"
                    placeholder="请输入订单号"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="收货人">
                  <el-input
                    v-model="queryForm.receiverName"
                    placeholder="请输入收货人"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="联系电话">
                  <el-input
                    v-model="queryForm.receiverPhone"
                    placeholder="请输入联系电话"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="订单状态">
                  <el-select v-model="queryForm.status" placeholder="请选择订单状态" clearable>
                    <el-option
                      v-for="item in orderStatusOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="配送时段">
                  <el-input
                    v-model="queryForm.deliveryTimeSlot"
                    placeholder="请输入配送时段"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <div class="filter-actions">
                  <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
                  <el-button icon="el-icon-refresh-left" @click="handleReset">重置</el-button>
                  <el-button
                    v-permission="['order:list:view']"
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
        <el-table-column prop="orderNo" label="订单号" min-width="160" />
        <el-table-column prop="sourceTypeText" label="订单来源" min-width="110" />
        <el-table-column prop="waveNo" label="自动波次" min-width="220" />
        <el-table-column prop="receiverName" label="收货人" min-width="120" />
        <el-table-column prop="deliveryTimeSlot" label="配送时段" min-width="160" />
        <el-table-column prop="totalQty" label="总数量" min-width="100" />
        <el-table-column label="状态" min-width="120">
          <template slot-scope="scope">
            <el-tag :type="orderStatusTagMap[scope.row.status] || 'info'" effect="plain">
              {{ scope.row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template slot-scope="scope">
            <el-button v-permission="['order:list:view']" type="text" size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button v-permission="['order:list:update']" type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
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
      :title="dialogMode === 'create' ? '手工录入订单' : '编辑订单'"
      :visible.sync="dialogVisible"
      width="760px"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="订单号" prop="orderNo">
              <el-input
                v-model="form.orderNo"
                class="readonly-input"
                :disabled="true"
                :placeholder="dialogMode === 'create' ? '保存后自动生成订单号' : ''"
              />
            </el-form-item>
          </el-col>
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
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="收货人" prop="receiverName">
              <el-input v-model="form.receiverName" placeholder="请输入收货人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.receiverPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="配送时段" prop="deliveryTimeSlot">
              <el-select
                v-model="form.deliveryTimeSlot"
                class="full-width"
                placeholder="请选择配送时段"
              >
                <el-option
                  v-for="item in resolvedDeliveryTimeSlotOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="波次状态">
              <el-input :value="dialogMode === 'create' ? '保存后进入待分配，系统自动生成波次' : orderStatusLabelMap[form.status] || form.status" disabled />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="收货地址">
          <el-input v-model="form.deliveryAddress" placeholder="请填写或通过地图选择收货地址">
            <el-button slot="append" icon="el-icon-location-information" @click="openMapPicker">
              地图选址
            </el-button>
          </el-input>
        </el-form-item>

        <el-form-item label="订单金额">
          <el-input-number
            v-model="form.totalAmount"
            :min="0"
            :precision="2"
            controls-position="right"
            :disabled="true"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="订单明细" required>
          <div class="item-toolbar">
            <el-button v-permission="['order:list:create', 'order:list:update']" type="primary" plain size="mini" @click="handleAddItem">新增明细</el-button>
          </div>
          <el-table :data="form.itemList" border stripe size="mini">
            <el-table-column label="商品" min-width="220">
              <template slot-scope="scope">
                <el-select
                  v-model="scope.row.productId"
                  filterable
                  placeholder="请选择商品"
                  style="width: 100%"
                  @change="handleProductChange(scope.row)"
                >
                  <el-option
                    v-for="item in productOptions"
                    :key="item.id"
                    :label="`${item.productName} (${item.skuCode})`"
                    :value="item.id"
                  />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="数量" min-width="120">
              <template slot-scope="scope">
                <el-input-number
                  v-model="scope.row.orderQty"
                  :min="0.001"
                  :precision="3"
                  controls-position="right"
                  style="width: 100%"
                  @change="syncItemTotals"
                />
              </template>
            </el-table-column>
            <el-table-column label="单价" min-width="120">
              <template slot-scope="scope">
                <el-input-number
                  v-model="scope.row.unitPrice"
                  :min="0"
                  :precision="2"
                  controls-position="right"
                  style="width: 100%"
                  @change="syncItemTotals"
                />
              </template>
            </el-table-column>
            <el-table-column label="金额" min-width="120">
              <template slot-scope="scope">
                <span>{{ formatItemAmount(scope.row) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template slot-scope="scope">
                <el-button
                  v-permission="['order:list:create', 'order:list:update']"
                  type="text"
                  size="small"
                  :disabled="form.itemList.length === 1"
                  @click="handleRemoveItem(scope.$index)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="handleCancel">取消</el-button>
        <el-button v-if="dialogMode === 'create'" @click="handleFormReset">重置</el-button>
        <el-button v-permission="['order:list:create', 'order:list:update']" type="primary" :loading="submitLoading" @click="handleSubmit">保存</el-button>
      </div>
    </el-dialog>

    <warehouse-address-picker
      :visible.sync="mapDialogVisible"
      :initial-address="form.deliveryAddress"
      @selected="handleAddressSelected"
    />

    <el-dialog
      title="订单详情"
      :visible.sync="detailDialogVisible"
      width="900px"
      top="6vh"
    >
      <div v-loading="detailLoading" class="order-detail-shell">
        <template v-if="detailData">
          <section class="detail-hero">
            <div class="detail-hero-main">
              <div class="detail-eyebrow">Order Snapshot</div>
              <h2 class="detail-order-no">{{ detailData.orderNo }}</h2>
              <div class="detail-hero-meta">
                <span>自动波次：{{ detailData.waveNo || "未生成" }}</span>
                <span>仓库：{{ resolveWarehouseName(detailData.warehouseId) || "-" }}</span>
              </div>
            </div>
            <div class="detail-status-stack">
              <el-tag :type="orderStatusTagMap[detailData.status] || 'info'" effect="dark" size="medium">
                {{ orderStatusLabelMap[detailData.status] || detailData.status }}
              </el-tag>
              <div class="detail-status-note">订单进入自动波次后将由系统推进后续状态</div>
            </div>
          </section>

          <section class="detail-metrics">
            <article class="metric-card">
              <span class="metric-label">订单金额</span>
              <strong class="metric-value">¥{{ formatCurrency(detailData.totalAmount) }}</strong>
            </article>
            <article class="metric-card">
              <span class="metric-label">商品总数</span>
              <strong class="metric-value">{{ formatQuantity(detailData.totalQty) }}</strong>
            </article>
            <article class="metric-card">
              <span class="metric-label">配送时段</span>
              <strong class="metric-value metric-text">{{ detailData.deliveryTimeSlot || "-" }}</strong>
            </article>
            <article class="metric-card">
              <span class="metric-label">订单来源</span>
              <strong class="metric-value metric-text">{{ resolveSourceTypeText(detailData.sourceType) }}</strong>
            </article>
          </section>

          <section class="detail-grid">
            <article class="detail-panel">
              <div class="detail-panel-title">收货信息</div>
              <div class="detail-field-list">
                <div class="detail-field">
                  <span class="detail-field-label">收货人</span>
                  <span class="detail-field-value">{{ detailData.receiverName || "-" }}</span>
                </div>
                <div class="detail-field">
                  <span class="detail-field-label">联系电话</span>
                  <span class="detail-field-value">{{ detailData.receiverPhone || "-" }}</span>
                </div>
                <div class="detail-field detail-field-block">
                  <span class="detail-field-label">收货地址</span>
                  <span class="detail-field-value">{{ detailData.deliveryAddress || "-" }}</span>
                </div>
              </div>
            </article>

            <article class="detail-panel">
              <div class="detail-panel-title">业务备注</div>
              <div class="detail-remark">
                {{ detailData.remark || "暂无备注信息" }}
              </div>
            </article>
          </section>

          <section class="detail-panel detail-panel-table">
            <div class="detail-panel-title">订单明细</div>
            <el-table :data="detailData.itemList || []" border stripe size="mini">
              <el-table-column prop="productName" label="商品名称" min-width="200" />
              <el-table-column prop="unit" label="单位" min-width="90" />
              <el-table-column label="下单数量" min-width="110">
                <template slot-scope="scope">
                  {{ formatQuantity(scope.row.orderQty) }}
                </template>
              </el-table-column>
              <el-table-column label="已拣数量" min-width="110">
                <template slot-scope="scope">
                  {{ formatQuantity(scope.row.pickedQty) }}
                </template>
              </el-table-column>
              <el-table-column label="已出库数量" min-width="120">
                <template slot-scope="scope">
                  {{ formatQuantity(scope.row.shippedQty) }}
                </template>
              </el-table-column>
              <el-table-column label="单价" min-width="100">
                <template slot-scope="scope">
                  ¥{{ formatCurrency(scope.row.unitPrice) }}
                </template>
              </el-table-column>
              <el-table-column label="金额" min-width="110">
                <template slot-scope="scope">
                  ¥{{ formatCurrency(scope.row.amount) }}
                </template>
              </el-table-column>
            </el-table>
          </section>
        </template>
      </div>

      <div slot="footer">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  createOrder,
  exportOrders,
  getOrderDetail,
  getOrderPage,
  getOrderWarehouseOptions,
  updateOrder
} from "@/api/order";
import { getProductOptions } from "@/api/product";
import WarehouseAddressPicker from "@/components/WarehouseAddressPicker.vue";
import { downloadBlob } from "@/utils/download";

const IMMEDIATE_DELIVERY_VALUE = "IMMEDIATE";

const orderStatusOptions = [
  { value: "WAIT_PAY", label: "待支付" },
  { value: "PENDING", label: "待处理" },
  { value: "PICKING", label: "拣货中" },
  { value: "WAIT_OUTBOUND", label: "配送中" },
  { value: "FINISHED", label: "已完成" },
  { value: "CANCELLED", label: "已取消" }
];

const orderStatusLabelMap = orderStatusOptions.reduce((accumulator, item) => {
  accumulator[item.value] = item.label;
  return accumulator;
}, {
  ALLOCATED: "拣货中"
});

const orderStatusTagMap = {
  WAIT_PAY: "danger",
  PENDING: "info",
  ALLOCATED: "",
  PICKING: "warning",
  WAIT_OUTBOUND: "warning",
  FINISHED: "success",
  CANCELLED: "info"
};

const createDefaultItem = () => ({
  productId: null,
  orderQty: 1,
  unitPrice: 0
});

const createDefaultQueryForm = () => ({
  current: 1,
  size: 10,
  orderNo: "",
  receiverName: "",
  receiverPhone: "",
  status: "",
  deliveryTimeSlot: ""
});

const createDefaultForm = () => ({
  orderNo: "",
  warehouseId: null,
  receiverName: "",
  receiverPhone: "",
  deliveryAddress: "",
  deliveryTimeSlot: IMMEDIATE_DELIVERY_VALUE,
  status: "PENDING",
  totalAmount: 0,
  totalQty: 0,
  itemList: [createDefaultItem()],
  remark: ""
});

export default {
  name: "OrderListPage",
  components: {
    WarehouseAddressPicker
  },
  computed: {
    activeFilterCount() {
      return [
        this.queryForm.orderNo,
        this.queryForm.receiverName,
        this.queryForm.receiverPhone,
        this.queryForm.status,
        this.queryForm.deliveryTimeSlot
      ].filter((item) => String(item || "").trim()).length;
    },
    resolvedDeliveryTimeSlotOptions() {
      const options = this.buildDeliveryTimeSlotOptions();
      if (!this.form.deliveryTimeSlot) {
        return options;
      }
      const exists = options.some((item) => item.value === this.form.deliveryTimeSlot);
      if (exists) {
        return options;
      }
      return [
        {
          value: this.form.deliveryTimeSlot,
          label: `${this.form.deliveryTimeSlot}（历史数据）`
        },
        ...options
      ];
    }
  },
  data() {
    return {
      loading: false,
      exporting: false,
      submitLoading: false,
      dialogVisible: false,
      mapDialogVisible: false,
      detailDialogVisible: false,
      detailLoading: false,
      deliveryTimeBase: Date.now(),
      filterExpanded: false,
      dialogMode: "create",
      editingId: null,
      createDraft: createDefaultForm(),
      total: 0,
      warehouseOptions: [],
      productOptions: [],
      orderStatusOptions,
      orderStatusLabelMap,
      orderStatusTagMap,
      queryForm: createDefaultQueryForm(),
      tableData: [],
      detailData: null,
      form: createDefaultForm(),
      rules: {
        warehouseId: [{ required: true, message: "请选择仓库", trigger: "change" }],
        receiverName: [{ required: true, message: "请输入收货人", trigger: "blur" }],
        deliveryTimeSlot: [{ required: true, message: "请选择配送时段", trigger: "change" }]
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
      ["orderNo", "receiverName", "receiverPhone", "status", "deliveryTimeSlot"].forEach((key) => {
        const value = this.queryForm[key];
        if (String(value || "").trim()) {
          params[key] = String(value).trim();
        }
      });
      return params;
    },
    async initializePage() {
      await Promise.all([
        this.fetchData(),
        this.fetchWarehouseOptions(),
        this.fetchProductOptions()
      ]);
    },
    async fetchWarehouseOptions() {
      const response = await getOrderWarehouseOptions();
      this.warehouseOptions = response.data || [];
    },
    async fetchProductOptions() {
      const response = await getProductOptions();
      this.productOptions = response.data || [];
    },
    async fetchData() {
      this.loading = true;
      try {
        const response = await getOrderPage(this.buildQueryParams());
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
        const blob = await exportOrders(this.buildQueryParams(false));
        downloadBlob(blob, `订单列表-${new Date().getTime()}.csv`);
      } finally {
        this.exporting = false;
      }
    },
    handleCreate() {
      this.dialogMode = "create";
      this.editingId = null;
      this.refreshDeliveryTimeBase();
      this.resetDialogForm(this.createDraft);
      this.syncItemTotals();
      this.dialogVisible = true;
    },
    async handleView(row) {
      this.detailDialogVisible = true;
      this.detailLoading = true;
      try {
        const response = await getOrderDetail(row.id);
        this.detailData = response.data || null;
      } finally {
        this.detailLoading = false;
      }
    },
    async handleEdit(row) {
      if (row.status !== "PENDING") {
        this.$message.warning("订单已进入波次或出库流程，不可编辑");
        return;
      }
      this.dialogMode = "edit";
      this.editingId = row.id;
      const response = await getOrderDetail(row.id);
      const detail = response.data || {};
      this.form = {
        ...createDefaultForm(),
        ...detail,
        itemList: (detail.itemList || []).length
          ? detail.itemList.map((item) => ({
              productId: item.productId,
              orderQty: Number(item.orderQty || 0),
              unitPrice: Number(item.unitPrice || 0)
            }))
          : [createDefaultItem()]
      };
      this.syncItemTotals();
      this.dialogVisible = true;
    },
    async handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) {
          return;
        }
        if (!this.form.itemList.length || this.form.itemList.some((item) => !item.productId)) {
          this.$message.warning("请至少维护一条完整的订单明细");
          return;
        }
        this.submitLoading = true;
        try {
          this.syncItemTotals();
          const payload = {
            warehouseId: this.form.warehouseId,
            receiverName: this.form.receiverName,
            receiverPhone: this.form.receiverPhone,
            deliveryAddress: this.form.deliveryAddress,
            deliveryTimeSlot: this.resolveSubmitDeliveryTimeSlot(),
            remark: this.form.remark,
            itemList: this.form.itemList.map((item) => ({
              productId: item.productId,
              orderQty: Number(item.orderQty || 0),
              unitPrice: Number(item.unitPrice || 0)
            }))
          };
          if (this.dialogMode === "create") {
            await createOrder(payload);
            this.$message.success("新增订单成功");
            this.createDraft = createDefaultForm();
            this.resetDialogForm(createDefaultForm());
          } else {
            await updateOrder(this.editingId, payload);
            this.$message.success("更新订单成功");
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
    openMapPicker() {
      this.mapDialogVisible = true;
    },
    handleAddressSelected(payload) {
      this.form.deliveryAddress = payload && payload.address ? payload.address : "";
    },
    handleFormReset() {
      this.refreshDeliveryTimeBase();
      this.createDraft = createDefaultForm();
      this.resetDialogForm(createDefaultForm());
      this.syncItemTotals();
    },
    handleAddItem() {
      this.form.itemList.push(createDefaultItem());
    },
    handleRemoveItem(index) {
      this.form.itemList.splice(index, 1);
      this.syncItemTotals();
    },
    handleProductChange(row) {
      const product = this.productOptions.find((item) => item.id === row.productId);
      if (product) {
        row.unitPrice = Number(product.salePrice || 0);
      }
      this.syncItemTotals();
    },
    syncItemTotals() {
      const totalQty = this.form.itemList.reduce((sum, item) => sum + Number(item.orderQty || 0), 0);
      const totalAmount = this.form.itemList.reduce(
        (sum, item) => sum + Number(item.orderQty || 0) * Number(item.unitPrice || 0),
        0
      );
      this.form.totalQty = Number(totalQty.toFixed(3));
      this.form.totalAmount = Number(totalAmount.toFixed(2));
    },
    formatItemAmount(row) {
      const amount = Number(row.orderQty || 0) * Number(row.unitPrice || 0);
      return amount.toFixed(2);
    },
    formatCurrency(value) {
      return Number(value || 0).toFixed(2);
    },
    formatQuantity(value) {
      return Number(value || 0).toFixed(3).replace(/\.?0+$/, "");
    },
    resolveWarehouseName(warehouseId) {
      const warehouse = this.warehouseOptions.find((item) => item.id === warehouseId);
      return warehouse ? warehouse.warehouseName : "";
    },
    resolveSourceTypeText(sourceType) {
      return sourceType === "MINIAPP" ? "小程序订单" : "手工录入";
    },
    refreshDeliveryTimeBase() {
      this.deliveryTimeBase = Date.now();
    },
    buildDeliveryTimeSlotOptions() {
      const now = new Date(this.deliveryTimeBase);
      return [
        {
          value: IMMEDIATE_DELIVERY_VALUE,
          label: `立即送出（${this.buildImmediateDeliveryRange(now)}）`
        },
        ...this.buildReservedDeliveryTimeSlots(now)
      ];
    },
    buildImmediateDeliveryRange(referenceTime) {
      const startTime = new Date(referenceTime.getTime() + 10 * 60 * 1000);
      const endTime = new Date(startTime.getTime() + 30 * 60 * 1000);
      return `${this.formatTime(startTime)}-${this.formatTime(endTime)}`;
    },
    buildReservedDeliveryTimeSlots(referenceTime) {
      const nextSlotStart = this.ceilToNextHalfHour(referenceTime);
      const tomorrowStart = new Date(referenceTime);
      tomorrowStart.setHours(24, 0, 0, 0);
      const dayAfterTomorrowStart = new Date(tomorrowStart);
      dayAfterTomorrowStart.setDate(dayAfterTomorrowStart.getDate() + 1);

      const options = [];
      for (let cursor = new Date(nextSlotStart); cursor < dayAfterTomorrowStart; cursor = new Date(cursor.getTime() + 30 * 60 * 1000)) {
        const endTime = new Date(cursor.getTime() + 30 * 60 * 1000);
        const prefix = cursor < tomorrowStart ? "今日" : "明日";
        const label = `${prefix} ${this.formatTime(cursor)}-${this.formatTime(endTime)}`;
        options.push({
          value: label,
          label
        });
      }
      return options;
    },
    ceilToNextHalfHour(referenceTime) {
      const slot = new Date(referenceTime);
      slot.setSeconds(0, 0);
      const minutes = slot.getMinutes();
      if (minutes === 0 || minutes === 30) {
        slot.setMinutes(minutes + 30);
        return slot;
      }
      if (minutes < 30) {
        slot.setMinutes(30, 0, 0);
        return slot;
      }
      slot.setHours(slot.getHours() + 1, 0, 0, 0);
      return slot;
    },
    formatTime(date) {
      const hours = String(date.getHours()).padStart(2, "0");
      const minutes = String(date.getMinutes()).padStart(2, "0");
      return `${hours}:${minutes}`;
    },
    resolveSubmitDeliveryTimeSlot() {
      if (this.form.deliveryTimeSlot === IMMEDIATE_DELIVERY_VALUE) {
        return this.buildImmediateDeliveryRange(new Date());
      }
      return this.form.deliveryTimeSlot;
    },
    handleDialogClosed() {
      if (this.dialogMode === "create") {
        this.createDraft = {
          ...createDefaultForm(),
          ...this.form,
          itemList: (this.form.itemList || []).map((item) => ({
            ...createDefaultItem(),
            ...item
          }))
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
        ...formData,
        itemList: (formData.itemList && formData.itemList.length)
          ? formData.itemList.map((item) => ({
              ...createDefaultItem(),
              ...item
            }))
          : [createDefaultItem()]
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
.readonly-input :deep(.el-input__inner) {
  cursor: not-allowed;
}

.full-width {
  width: 100%;
}

.order-detail-shell {
  min-height: 280px;
}

.detail-hero {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 18px;
  padding: 22px 24px;
  border-radius: 22px;
  background:
    linear-gradient(135deg, rgba(10, 31, 47, 0.98), rgba(19, 57, 82, 0.92)),
    radial-gradient(circle at top right, rgba(109, 206, 255, 0.18), transparent 42%);
  color: #eef8ff;
}

.detail-eyebrow {
  font-size: 11px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: rgba(172, 224, 255, 0.88);
}

.detail-order-no {
  margin: 10px 0 8px;
  font-size: 28px;
  line-height: 1.1;
  color: #ffffff;
}

.detail-hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 18px;
  font-size: 13px;
  color: rgba(230, 243, 252, 0.82);
}

.detail-status-stack {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
  max-width: 220px;
}

.detail-status-note {
  font-size: 12px;
  line-height: 1.6;
  text-align: right;
  color: rgba(226, 240, 250, 0.76);
}

.detail-metrics {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-top: 18px;
}

.metric-card,
.detail-panel {
  border-radius: 20px;
  background: linear-gradient(180deg, #ffffff, #f7fafc);
  box-shadow:
    inset 0 0 0 1px rgba(17, 40, 60, 0.06),
    0 14px 32px rgba(17, 40, 60, 0.08);
}

.metric-card {
  padding: 18px 20px;
}

.metric-label {
  display: block;
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #6a7e91;
}

.metric-value {
  display: block;
  margin-top: 10px;
  font-size: 28px;
  line-height: 1.2;
  color: #17324f;
}

.metric-text {
  font-size: 18px;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1.3fr 1fr;
  gap: 14px;
  margin-top: 18px;
}

.detail-panel {
  padding: 18px 20px;
}

.detail-panel-table {
  margin-top: 18px;
}

.detail-panel-title {
  margin-bottom: 14px;
  font-size: 14px;
  font-weight: 700;
  color: #17324f;
}

.detail-field-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px 18px;
}

.detail-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.detail-field-block {
  grid-column: 1 / -1;
}

.detail-field-label {
  font-size: 12px;
  color: #6f8397;
}

.detail-field-value,
.detail-remark {
  color: #16324f;
  font-size: 14px;
  line-height: 1.7;
  word-break: break-word;
}

.item-toolbar {
  margin-bottom: 8px;
}

.order-page-card {
  padding: 20px;
}

.order-filter-panel {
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

.order-filter-form :deep(.el-form-item) {
  margin: 0;
}

.order-filter-form :deep(.el-form-item__label) {
  padding-bottom: 6px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.order-filter-form :deep(.el-input),
.order-filter-form :deep(.el-select) {
  width: 100%;
}

.order-filter-form :deep(.el-input__inner),
.order-filter-form :deep(.el-select .el-input__inner) {
  height: 38px;
  border-color: #d9e5f1;
  border-radius: 10px;
  background-color: #fff;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}

.order-filter-form :deep(.el-input__inner:focus) {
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

@media (max-width: 900px) {
  .detail-hero,
  .detail-grid {
    grid-template-columns: 1fr;
    display: grid;
  }

  .detail-status-stack {
    align-items: flex-start;
    max-width: none;
  }

  .detail-status-note {
    text-align: left;
  }

  .detail-metrics,
  .detail-field-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .order-page-card {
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
