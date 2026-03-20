<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">订单列表</h1>
        <div>订单中心骨架页，后续接入订单导入、异常处理、锁库存和波次分配。</div>
      </div>
      <div class="toolbar-actions">
        <el-button type="primary">手工录入</el-button>
        <el-button>Excel 导入</el-button>
      </div>
    </div>

    <section class="page-card" style="padding: 20px">
      <el-table :data="tableData" border stripe>
        <el-table-column prop="orderNo" label="订单号" min-width="160" />
        <el-table-column prop="receiverName" label="收货人" min-width="120" />
        <el-table-column prop="deliveryTimeSlot" label="配送时段" min-width="160" />
        <el-table-column prop="totalQty" label="总数量" min-width="100" />
        <el-table-column prop="statusText" label="状态" min-width="120" />
      </el-table>
    </section>
  </div>
</template>

<script>
export default {
  name: "OrderListPage",
  data() {
    return {
      tableData: [
        {
          orderNo: "SO20260320001",
          receiverName: "张三",
          deliveryTimeSlot: "今日 18:00-19:00",
          totalQty: 6,
          statusText: "待分配"
        }
      ]
    };
  }
};
</script>

