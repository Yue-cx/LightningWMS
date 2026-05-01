<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">操作日志</h1>
      </div>
    </div>

    <section class="page-card oper-log-page-card">
      <div class="oper-log-filter-panel">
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
          <el-button
            v-if="activeFilterCount > 0"
            size="small"
            icon="el-icon-refresh-left"
            @click="handleReset"
          >
            重置条件
          </el-button>
        </div>

        <el-collapse-transition>
          <div v-show="filterExpanded" class="filter-body">
            <el-form :model="queryParams" class="oper-log-filter-form" label-position="top" @submit.native.prevent>
              <div class="filter-grid">
                <el-form-item label="模块">
                  <el-select
                    v-model="queryParams.moduleName"
                    placeholder="请选择模块"
                    clearable
                    filterable
                  >
                    <el-option
                      v-for="item in moduleOptions"
                      :key="item"
                      :label="item"
                      :value="item"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="操作类型">
                  <el-select v-model="queryParams.businessType" placeholder="请选择操作类型" clearable>
                    <el-option
                      v-for="item in businessTypeOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="操作账号">
                  <el-input
                    v-model="queryParams.operatorName"
                    placeholder="请输入操作账号"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="请求方式">
                  <el-select v-model="queryParams.requestMethod" placeholder="请选择请求方式" clearable>
                    <el-option
                      v-for="item in requestMethodOptions"
                      :key="item"
                      :label="item"
                      :value="item"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="请求地址">
                  <el-input
                    v-model="queryParams.requestUrl"
                    placeholder="请输入请求地址"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="IP地址">
                  <el-input
                    v-model="queryParams.ip"
                    placeholder="请输入IP地址"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="操作说明">
                  <el-input
                    v-model="queryParams.remark"
                    placeholder="请输入说明"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="操作时间" class="filter-item--wide">
                  <el-date-picker
                    v-model="queryParams.operateTimeRange"
                    type="datetimerange"
                    value-format="yyyy-MM-dd HH:mm:ss"
                    range-separator="至"
                    start-placeholder="开始时间"
                    end-placeholder="结束时间"
                    clearable
                  />
                </el-form-item>
                <div class="filter-actions">
                  <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
                  <el-button icon="el-icon-refresh-left" @click="handleReset">重置</el-button>
                  <el-button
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

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="operateTime" label="操作时间" min-width="170" />
        <el-table-column prop="moduleName" label="模块" min-width="120" />
        <el-table-column prop="businessTypeText" label="类型" width="120" />
        <el-table-column prop="operatorName" label="操作账号" width="120" />
        <el-table-column prop="requestMethod" label="请求方式" width="100" />
        <el-table-column prop="requestUrl" label="请求地址" min-width="240" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP" width="140" />
        <el-table-column prop="remark" label="说明" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="100" fixed="right">
          <template slot-scope="{ row }">
            <el-button type="text" @click="handleViewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :current-page="queryParams.current"
          :page-size="queryParams.size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          @current-change="handleCurrentChange"
          @size-change="handleSizeChange"
        />
      </div>
    </section>

    <el-dialog title="日志详情" :visible.sync="detailVisible" width="760px">
      <div v-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="模块">{{ detail.moduleName }}</el-descriptions-item>
          <el-descriptions-item label="操作类型">{{ detail.businessTypeText }}</el-descriptions-item>
          <el-descriptions-item label="操作账号">{{ detail.operatorName || "-" }}</el-descriptions-item>
          <el-descriptions-item label="操作账号ID">{{ detail.operatorId || "-" }}</el-descriptions-item>
          <el-descriptions-item label="请求方式">{{ detail.requestMethod || "-" }}</el-descriptions-item>
          <el-descriptions-item label="IP">{{ detail.ip || "-" }}</el-descriptions-item>
          <el-descriptions-item label="操作时间" :span="2">{{ detail.operateTime || "-" }}</el-descriptions-item>
          <el-descriptions-item label="请求地址" :span="2">{{ detail.requestUrl || "-" }}</el-descriptions-item>
          <el-descriptions-item label="说明" :span="2">{{ detail.remark || "-" }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail-block">
          <div class="detail-block__title">请求参数</div>
          <pre class="detail-block__content">{{ formatJson(detail.requestParam) }}</pre>
        </div>

        <div class="detail-block">
          <div class="detail-block__title">响应结果</div>
          <pre class="detail-block__content">{{ formatJson(detail.responseData) }}</pre>
        </div>
      </div>
      <span slot="footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { exportOperateLogs, getOperateLogDetail, getOperateLogs } from "@/api/log";
import { downloadBlob } from "@/utils/download";

const defaultQueryParams = () => ({
  current: 1,
  size: 10,
  moduleName: "",
  businessType: "",
  operatorName: "",
  requestMethod: "",
  requestUrl: "",
  ip: "",
  remark: "",
  operateTimeRange: []
});

export default {
  name: "SystemOperLog",
  data() {
    return {
      loading: false,
      exporting: false,
      detailVisible: false,
      tableData: [],
      total: 0,
      detail: null,
      filterExpanded: false,
      queryParams: defaultQueryParams(),
      moduleOptions: [
        "个人中心",
        "用户管理",
        "角色管理",
        "菜单管理",
        "字典管理",
        "参数配置",
        "商品分类",
        "商品管理",
        "仓库管理",
        "库存总览",
        "采购管理",
        "采购入库",
        "订单管理",
        "波次管理",
        "拣货任务",
        "出库复核",
        "出库管理"
      ],
      businessTypeOptions: [
        { label: "新增", value: "CREATE" },
        { label: "更新", value: "UPDATE" },
        { label: "状态变更", value: "STATUS" },
        { label: "确认入库", value: "INBOUND" },
        { label: "复核", value: "REVIEW" },
        { label: "确认", value: "CONFIRM" },
        { label: "领取任务", value: "RECEIVE" },
        { label: "开始执行", value: "START" },
        { label: "完成执行", value: "FINISH" },
        { label: "导出", value: "EXPORT" },
        { label: "分配角色", value: "ROLE" }
      ],
      requestMethodOptions: ["GET", "POST", "PUT", "DELETE"]
    };
  },
  created() {
    this.fetchData();
  },
  computed: {
    activeFilterCount() {
      const fields = [
        this.queryParams.moduleName,
        this.queryParams.businessType,
        this.queryParams.operatorName,
        this.queryParams.requestMethod,
        this.queryParams.requestUrl,
        this.queryParams.ip,
        this.queryParams.remark
      ];
      const textCount = fields.filter((item) => String(item || "").trim()).length;
      const timeCount = (this.queryParams.operateTimeRange || []).length ? 1 : 0;
      return textCount + timeCount;
    }
  },
  methods: {
    async fetchData() {
      this.loading = true;
      try {
        const response = await getOperateLogs(this.buildQueryParams());
        const page = response.data || {};
        this.tableData = page.records || [];
        this.total = page.total || 0;
      } finally {
        this.loading = false;
      }
    },
    handleSearch() {
      this.queryParams.current = 1;
      this.fetchData();
    },
    handleReset() {
      this.queryParams = defaultQueryParams();
      this.fetchData();
    },
    toggleFilterPanel() {
      this.filterExpanded = !this.filterExpanded;
    },
    handleCurrentChange(current) {
      this.queryParams.current = current;
      this.fetchData();
    },
    handleSizeChange(size) {
      this.queryParams.size = size;
      this.queryParams.current = 1;
      this.fetchData();
    },
    async handleViewDetail(row) {
      const response = await getOperateLogDetail(row.id);
      this.detail = response.data;
      this.detailVisible = true;
    },
    async handleExport() {
      this.exporting = true;
      try {
        const blob = await exportOperateLogs(this.buildQueryParams());
        downloadBlob(blob, `操作日志-${new Date().getTime()}.csv`);
      } finally {
        this.exporting = false;
      }
    },
    buildQueryParams() {
      const { operateTimeRange, ...params } = this.queryParams;
      const [startTime, endTime] = operateTimeRange || [];
      return {
        ...params,
        startTime: startTime || "",
        endTime: endTime || ""
      };
    },
    formatJson(value) {
      if (!value) {
        return "-";
      }
      try {
        return JSON.stringify(JSON.parse(value), null, 2);
      } catch (error) {
        return value;
      }
    }
  }
};
</script>

<style scoped>
.oper-log-page-card {
  padding: 20px;
}

.oper-log-filter-panel {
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

.oper-log-filter-form .el-form-item {
  margin: 0;
}

.oper-log-filter-form /deep/ .el-form-item__label {
  padding-bottom: 6px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.oper-log-filter-form /deep/ .el-input,
.oper-log-filter-form /deep/ .el-select,
.oper-log-filter-form /deep/ .el-date-editor {
  width: 100%;
}

.oper-log-filter-form /deep/ .el-input__inner {
  height: 38px;
  border-color: #d9e5f1;
  border-radius: 10px;
  background-color: #fff;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}

.oper-log-filter-form /deep/ .el-input__inner:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.12);
}

.filter-item--wide {
  grid-column: span 2;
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
  margin-top: 16px;
}

.detail-block {
  margin-top: 16px;
}

.detail-block__title {
  margin-bottom: 8px;
  font-weight: 600;
  color: #303133;
}

.detail-block__content {
  max-height: 240px;
  padding: 12px;
  overflow: auto;
  background: #0f172a;
  border-radius: 8px;
  color: #e2e8f0;
  font-size: 12px;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-all;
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

  .filter-item--wide {
    grid-column: span 1;
  }

  .filter-actions {
    justify-content: flex-start;
  }
}
</style>
