<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">拣货任务</h1>
        <div>拣货出库模块骨架页，后续接入波次下发、拣货执行、缺货上报和出库复核。</div>
      </div>
      <div class="toolbar-actions">
        <el-button type="primary">领取任务</el-button>
        <el-button>完成拣货</el-button>
      </div>
    </div>

    <section class="page-card" style="padding: 20px">
      <el-table :data="tableData" border stripe>
        <el-table-column prop="taskNo" label="任务号" min-width="160" />
        <el-table-column prop="waveNo" label="波次号" min-width="160" />
        <el-table-column prop="assigneeName" label="执行人" min-width="120" />
        <el-table-column prop="totalQty" label="总数量" min-width="100" />
        <el-table-column prop="statusText" label="状态" min-width="120" />
      </el-table>
    </section>
  </div>
</template>

<script>
export default {
  name: "OutboundTaskPage",
  data() {
    return {
      tableData: [
        {
          taskNo: "PT20260320001",
          waveNo: "WB20260320001",
          assigneeName: "李四",
          totalQty: 18,
          statusText: "待领取"
        }
      ]
    };
  }
};
</script>

