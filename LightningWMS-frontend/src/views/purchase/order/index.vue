<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">采购单</h1>
        <div>采购与入库主链路的起点页面，后续接入新增、审核、到货登记和入库流程。</div>
      </div>
      <div class="toolbar-actions">
        <el-button type="primary">新建采购单</el-button>
        <el-button>提交审核</el-button>
      </div>
    </div>

    <section class="page-card" style="padding: 20px">
      <el-table :data="tableData" border stripe>
        <el-table-column prop="orderNo" label="采购单号" min-width="160" />
        <el-table-column prop="supplierName" label="供应商" min-width="160" />
        <el-table-column prop="expectedArrivalDate" label="预计到货" min-width="120" />
        <el-table-column prop="totalAmount" label="总金额" min-width="100" />
        <el-table-column prop="statusText" label="状态" min-width="120" />
      </el-table>
    </section>
  </div>
</template>

<script>
export default {
  name: "PurchaseOrderPage",
  data() {
    return {
      tableData: [
        {
          orderNo: "PO20260320001",
          supplierName: "优鲜供应链",
          expectedArrivalDate: "2026-03-21",
          totalAmount: "580.00",
          statusText: "待审核"
        }
      ]
    };
  }
};
</script>

