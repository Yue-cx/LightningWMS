<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">分析看板</h1>
        <div>后续将在这里接入库存预警、商品周转、履约效率和出入库趋势图表。</div>
      </div>
      <div class="toolbar-actions">
        <el-button>刷新数据</el-button>
      </div>
    </div>

    <div class="analysis-grid">
      <div class="page-card chart-placeholder">
        <h3>库存预警概览</h3>
        <p>一期骨架阶段保留图表占位区域，后续接入 ECharts。</p>
      </div>
      <div class="page-card chart-placeholder">
        <h3>履约效率趋势</h3>
        <p>后续展示订单接收、分波次、拣货、出库全链路时效。</p>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "AnalysisOverviewPage"
};
</script>

<style scoped>
.analysis-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.chart-placeholder {
  min-height: 280px;
  padding: 20px;
}

.chart-placeholder h3 {
  margin-top: 0;
}
</style>
