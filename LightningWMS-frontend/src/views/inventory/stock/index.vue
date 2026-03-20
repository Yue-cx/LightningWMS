<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">库存总览</h1>
        <div>库存模块骨架页面，后续接入库存流水、预警、锁定和调整逻辑。</div>
      </div>
      <div class="toolbar-actions">
        <el-button type="primary">库存调整</el-button>
        <el-button>导出</el-button>
      </div>
    </div>

    <section class="page-card" style="padding: 20px">
      <el-table :data="tableData" border stripe>
        <el-table-column prop="productName" label="商品名称" min-width="180" />
        <el-table-column prop="locationCode" label="库位编码" min-width="120" />
        <el-table-column prop="qtyOnHand" label="现存量" min-width="100" />
        <el-table-column prop="qtyLocked" label="锁定量" min-width="100" />
        <el-table-column prop="qtyAvailable" label="可用量" min-width="100" />
        <el-table-column prop="safetyStock" label="安全库存" min-width="100" />
        <el-table-column prop="warningText" label="预警状态" min-width="100" />
      </el-table>
    </section>
  </div>
</template>

<script>
export default {
  name: "InventoryStockPage",
  data() {
    return {
      tableData: [
        {
          productName: "鲜牛奶 250ml",
          locationCode: "A-01-01",
          qtyOnHand: 120,
          qtyLocked: 10,
          qtyAvailable: 110,
          safetyStock: 30,
          warningText: "正常"
        },
        {
          productName: "香蕉 500g",
          locationCode: "B-02-03",
          qtyOnHand: 18,
          qtyLocked: 4,
          qtyAvailable: 14,
          safetyStock: 20,
          warningText: "低库存"
        }
      ]
    };
  }
};
</script>
