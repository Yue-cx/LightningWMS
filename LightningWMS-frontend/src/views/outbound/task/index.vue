<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">拣货任务</h1>
      </div>
      <div class="toolbar-actions">
        <el-button v-permission="['outbound:task:view']" type="primary" @click="fetchData">刷新任务</el-button>
      </div>
    </div>

    <section class="page-card task-page-card">
      <div class="task-filter-panel">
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
            <el-form :model="queryForm" class="task-filter-form" label-position="top" @submit.native.prevent>
              <div class="filter-grid">
                <el-form-item label="任务号">
                  <el-input
                    v-model="queryForm.taskNo"
                    placeholder="请输入任务号"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="波次号">
                  <el-input
                    v-model="queryForm.waveNo"
                    placeholder="请输入波次号"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="执行人">
                  <el-input
                    v-model="queryForm.assigneeName"
                    placeholder="请输入执行人"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="任务状态">
                  <el-select v-model="queryForm.status" placeholder="请选择任务状态" clearable>
                    <el-option
                      v-for="item in taskStatusOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
                <div class="filter-actions">
                  <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
                  <el-button icon="el-icon-refresh-left" @click="handleReset">重置</el-button>
                  <el-button
                    v-permission="['outbound:task:view']"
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
        <el-table-column prop="taskNo" label="任务号" min-width="160" />
        <el-table-column prop="waveNo" label="波次号" min-width="160" />
        <el-table-column prop="assigneeName" label="执行人" min-width="120" />
        <el-table-column prop="totalQty" label="总数量" min-width="100" />
        <el-table-column label="状态" min-width="120">
          <template slot-scope="scope">
            <el-tag :type="taskStatusTagMap[scope.row.status] || 'info'" effect="plain">
              {{ scope.row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button
              v-permission="['outbound:task:receive']"
              v-if="scope.row.status === 'WAIT_RECEIVE'"
              type="text"
              size="small"
              @click="handleReceive(scope.row)"
            >
              领取任务
            </el-button>
            <el-button
              v-permission="['outbound:task:start']"
              v-if="scope.row.status === 'WAIT_START'"
              type="text"
              size="small"
              @click="handleStart(scope.row)"
            >
              开始拣货
            </el-button>
            <el-button
              v-permission="['outbound:task:finish']"
              v-if="scope.row.status === 'PROCESSING'"
              type="text"
              size="small"
              @click="handleFinish(scope.row)"
            >
              完成拣货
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
      title="拣货任务详情"
      :visible.sync="detailVisible"
      width="620px"
    >
      <el-descriptions :column="2" border v-loading="detailLoading">
        <el-descriptions-item label="任务号">{{ detail.taskNo || "-" }}</el-descriptions-item>
        <el-descriptions-item label="波次号">{{ detail.waveNo || "-" }}</el-descriptions-item>
        <el-descriptions-item label="执行人">{{ detail.assigneeName || "-" }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.statusText || "-" }}</el-descriptions-item>
        <el-descriptions-item label="总数量">{{ detail.totalQty || "-" }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ detail.startTime || "-" }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ detail.finishTime || "-" }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || "-" }}</el-descriptions-item>
      </el-descriptions>

      <el-table
        v-if="detail.itemList && detail.itemList.length"
        :data="detail.itemList"
        border
        stripe
        size="mini"
        style="margin-top: 16px"
      >
        <el-table-column prop="orderNo" label="订单号" min-width="140" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="locationCode" label="库位" min-width="100" />
        <el-table-column prop="shouldPickQty" label="应拣数量" min-width="100" />
        <el-table-column prop="actualPickQty" label="实拣数量" min-width="100" />
        <el-table-column prop="statusText" label="明细状态" min-width="100" />
      </el-table>

      <div slot="footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  exportPickTasks,
  finishPickTask,
  getPickTaskDetail,
  getPickTaskPage,
  receivePickTask,
  startPickTask
} from "@/api/outbound";
import { downloadBlob } from "@/utils/download";

const taskStatusOptions = [
  { value: "WAIT_RECEIVE", label: "待领取" },
  { value: "WAIT_START", label: "待开始" },
  { value: "PROCESSING", label: "拣货中" },
  { value: "WAIT_REVIEW", label: "待复核" },
  { value: "FINISHED", label: "已完成" },
  { value: "EXCEPTION", label: "异常" }
];

const taskStatusTagMap = {
  WAIT_RECEIVE: "info",
  WAIT_START: "warning",
  PROCESSING: "warning",
  WAIT_REVIEW: "",
  FINISHED: "success",
  EXCEPTION: "danger"
};

const createDefaultQueryForm = () => ({
  current: 1,
  size: 10,
  taskNo: "",
  waveNo: "",
  assigneeName: "",
  status: ""
});

export default {
  name: "OutboundTaskPage",
  computed: {
    activeFilterCount() {
      return [
        this.queryForm.taskNo,
        this.queryForm.waveNo,
        this.queryForm.assigneeName,
        this.queryForm.status
      ].filter((item) => String(item || "").trim()).length;
    }
  },
  data() {
    return {
      loading: false,
      exporting: false,
      detailLoading: false,
      detailVisible: false,
      filterExpanded: false,
      total: 0,
      taskStatusOptions,
      taskStatusTagMap,
      queryForm: createDefaultQueryForm(),
      tableData: [],
      detail: {}
    };
  },
  created() {
    this.fetchData();
  },
  methods: {
    buildQueryParams(includePage = true) {
      const params = {};
      if (includePage) {
        params.current = this.queryForm.current;
        params.size = this.queryForm.size;
      }
      ["taskNo", "waveNo", "assigneeName", "status"].forEach((key) => {
        const value = this.queryForm[key];
        if (String(value || "").trim()) {
          params[key] = String(value).trim();
        }
      });
      return params;
    },
    async fetchData() {
      this.loading = true;
      try {
        const response = await getPickTaskPage(this.buildQueryParams());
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
        const blob = await exportPickTasks(this.buildQueryParams(false));
        downloadBlob(blob, `拣货任务-${new Date().getTime()}.csv`);
      } finally {
        this.exporting = false;
      }
    },
    async handleView(row) {
      this.detailVisible = true;
      this.detailLoading = true;
      try {
        const response = await getPickTaskDetail(row.id);
        this.detail = response.data || {};
      } finally {
        this.detailLoading = false;
      }
    },
    async handleReceive(row) {
      try {
        await this.$confirm(`确认领取任务「${row.taskNo}」吗？`, "提示", { type: "warning" });
        await receivePickTask(row.id);
        this.$message.success("领取任务成功");
        this.fetchData();
      } catch (error) {
        // User cancelled.
      }
    },
    async handleStart(row) {
      try {
        await this.$confirm(`确认开始执行任务「${row.taskNo}」吗？`, "提示", { type: "warning" });
        await startPickTask(row.id);
        this.$message.success("任务已开始");
        this.fetchData();
      } catch (error) {
        // User cancelled.
      }
    },
    async handleFinish(row) {
      try {
        await this.$confirm(`确认完成任务「${row.taskNo}」吗？`, "提示", { type: "warning" });
        await finishPickTask(row.id);
        this.$message.success("任务已完成，系统已自动生成待复核出库单");
        this.fetchData();
      } catch (error) {
        // User cancelled.
      }
    }
  }
};
</script>

<style scoped>
.task-page-card {
  padding: 20px;
}

.task-filter-panel {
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

.task-filter-form :deep(.el-form-item) {
  margin: 0;
}

.task-filter-form :deep(.el-form-item__label) {
  padding-bottom: 6px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.task-filter-form :deep(.el-input),
.task-filter-form :deep(.el-select) {
  width: 100%;
}

.task-filter-form :deep(.el-input__inner),
.task-filter-form :deep(.el-select .el-input__inner) {
  height: 38px;
  border-color: #d9e5f1;
  border-radius: 10px;
  background-color: #fff;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}

.task-filter-form :deep(.el-input__inner:focus) {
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

@media (max-width: 640px) {
  .task-page-card {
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
