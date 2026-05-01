<template>
  <el-dialog
    title="出库全链路追溯"
    :visible.sync="dialogVisible"
    width="1100px"
    top="5vh"
  >
    <div v-loading="loading" class="trace-dialog">
      <el-descriptions :column="3" border size="medium">
        <el-descriptions-item label="出库单号">{{ trace.outboundNo || "-" }}</el-descriptions-item>
        <el-descriptions-item label="复核状态">{{ trace.reviewStatusText || "-" }}</el-descriptions-item>
        <el-descriptions-item label="出库状态">{{ trace.outboundStatusText || "-" }}</el-descriptions-item>
        <el-descriptions-item label="复核人">{{ trace.reviewerName || "-" }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ trace.createTime || "-" }}</el-descriptions-item>
        <el-descriptions-item label="出库时间">{{ trace.outboundTime || "-" }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="3">{{ trace.remark || "-" }}</el-descriptions-item>
      </el-descriptions>

      <div class="trace-section">
        <div class="trace-section-title">波次信息</div>
        <el-descriptions :column="4" border size="small">
          <el-descriptions-item label="波次号">{{ trace.wave && trace.wave.waveNo ? trace.wave.waveNo : "-" }}</el-descriptions-item>
          <el-descriptions-item label="波次规则">{{ trace.wave && trace.wave.waveRule ? trace.wave.waveRule : "-" }}</el-descriptions-item>
          <el-descriptions-item label="波次状态">{{ trace.wave && trace.wave.statusText ? trace.wave.statusText : "-" }}</el-descriptions-item>
          <el-descriptions-item label="下发时间">{{ trace.wave && trace.wave.releaseTime ? trace.wave.releaseTime : "-" }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="trace-section">
        <div class="trace-section-title">流转时间线</div>
        <el-timeline v-if="timeline.length">
          <el-timeline-item
            v-for="(item, index) in timeline"
            :key="`${item.title || 'trace'}-${index}`"
            :timestamp="item.eventTime"
            placement="top"
          >
            <div class="timeline-title">{{ item.title }}</div>
            <div class="timeline-desc">{{ item.description }}</div>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无轨迹数据" :image-size="90" />
      </div>

      <div class="trace-grid">
        <div class="trace-section">
          <div class="trace-section-title">关联订单</div>
          <el-table :data="orderList" border stripe size="mini" max-height="260">
            <el-table-column prop="orderNo" label="订单号" min-width="140" />
            <el-table-column prop="receiverName" label="收货人" min-width="110" />
            <el-table-column prop="deliveryTimeSlot" label="配送时段" min-width="120" />
            <el-table-column prop="totalQty" label="总数量" min-width="90" />
            <el-table-column prop="statusText" label="状态" min-width="100" />
          </el-table>
        </div>

        <div class="trace-section">
          <div class="trace-section-title">拣货任务</div>
          <el-table :data="taskList" border stripe size="mini" max-height="260">
            <el-table-column prop="taskNo" label="任务号" min-width="140" />
            <el-table-column prop="assigneeName" label="执行人" min-width="100" />
            <el-table-column prop="statusText" label="状态" min-width="100" />
            <el-table-column prop="totalQty" label="总数量" min-width="90" />
            <el-table-column prop="startTime" label="开始时间" min-width="150" />
            <el-table-column prop="finishTime" label="完成时间" min-width="150" />
          </el-table>
        </div>
      </div>

      <div class="trace-section">
        <div class="trace-section-title">出库明细</div>
        <el-table :data="itemList" border stripe size="mini">
          <el-table-column prop="orderNo" label="订单号" min-width="140" />
          <el-table-column prop="productName" label="商品名称" min-width="180" />
          <el-table-column prop="shouldOutQty" label="应出库数量" min-width="110" />
          <el-table-column prop="actualOutQty" label="实出库数量" min-width="110" />
        </el-table>
      </div>

      <div class="trace-section">
        <div class="trace-section-title">库存流水</div>
        <el-table :data="inventoryRecordList" border stripe size="mini">
          <el-table-column prop="recordNo" label="流水号" min-width="170" />
          <el-table-column prop="productName" label="商品" min-width="150" />
          <el-table-column prop="locationCode" label="库位" min-width="100" />
          <el-table-column prop="bizTypeText" label="业务类型" min-width="100" />
          <el-table-column prop="changeTypeText" label="变更类型" min-width="100" />
          <el-table-column prop="qtyBefore" label="变更前" min-width="90" />
          <el-table-column prop="qtyChange" label="变更量" min-width="90" />
          <el-table-column prop="qtyAfter" label="变更后" min-width="90" />
          <el-table-column prop="operateTime" label="操作时间" min-width="160" />
        </el-table>
      </div>
    </div>

    <div slot="footer">
      <el-button @click="dialogVisible = false">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: "OutboundTraceDialog",
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    loading: {
      type: Boolean,
      default: false
    },
    traceData: {
      type: Object,
      default: () => ({})
    }
  },
  computed: {
    dialogVisible: {
      get() {
        return this.visible;
      },
      set(value) {
        this.$emit("update:visible", value);
      }
    },
    trace() {
      return this.traceData || {};
    },
    timeline() {
      return this.trace.traceTimeline || [];
    },
    orderList() {
      return this.trace.orderList || [];
    },
    taskList() {
      return this.trace.taskList || [];
    },
    itemList() {
      return this.trace.itemList || [];
    },
    inventoryRecordList() {
      return this.trace.inventoryRecordList || [];
    }
  }
};
</script>

<style scoped>
.trace-dialog {
  max-height: 72vh;
  overflow-y: auto;
  padding-right: 8px;
}

.trace-section {
  margin-top: 20px;
}

.trace-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
}

.trace-section-title {
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.timeline-title {
  font-weight: 600;
  color: #303133;
}

.timeline-desc {
  margin-top: 4px;
  color: #606266;
  line-height: 1.6;
}

@media (min-width: 960px) {
  .trace-grid {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
