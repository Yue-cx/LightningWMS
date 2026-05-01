<template>
  <div class="page-container">
    <div class="toolbar">
      <div>
        <h1 class="page-title">登录日志</h1>
      </div>
    </div>

    <section class="page-card login-log-page-card">
      <div class="login-log-filter-panel">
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
            <el-form :model="queryParams" class="login-log-filter-form" label-position="top" @submit.native.prevent>
              <div class="filter-grid">
                <el-form-item label="账号">
                  <el-input
                    v-model="queryParams.username"
                    placeholder="请输入账号"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="行为类型">
                  <el-select v-model="queryParams.actionType" placeholder="全部行为" clearable>
                    <el-option label="登录" value="LOGIN" />
                    <el-option label="注册" value="REGISTER" />
                    <el-option label="找回密码" value="FORGOT_PASSWORD" />
                    <el-option label="修改密码" value="UPDATE_PASSWORD" />
                  </el-select>
                </el-form-item>
                <el-form-item label="登录结果">
                  <el-select v-model="queryParams.loginStatus" placeholder="全部结果" clearable>
                    <el-option label="成功" value="SUCCESS" />
                    <el-option label="失败" value="FAIL" />
                  </el-select>
                </el-form-item>
                <el-form-item label="IP地址">
                  <el-input
                    v-model="queryParams.ip"
                    placeholder="请输入IP地址"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="结果信息">
                  <el-input
                    v-model="queryParams.message"
                    placeholder="请输入结果信息"
                    clearable
                    @keyup.enter.native="handleSearch"
                  />
                </el-form-item>
                <el-form-item label="发生时间" class="filter-item--wide">
                  <el-date-picker
                    v-model="queryParams.loginTimeRange"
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
        <el-table-column prop="loginTime" label="发生时间" min-width="170" />
        <el-table-column prop="username" label="账号" width="140" />
        <el-table-column prop="actionTypeText" label="行为类型" width="120">
          <template slot-scope="{ row }">
            <el-tag :type="resolveActionTypeTag(row.actionType)" size="small">
              {{ row.actionTypeText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="loginStatusText" label="结果" width="100">
          <template slot-scope="{ row }">
            <el-tag :type="row.loginStatus === 'SUCCESS' ? 'success' : 'danger'" size="small">
              {{ row.loginStatusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP" width="160" />
        <el-table-column prop="browser" label="浏览器" width="120" />
        <el-table-column prop="os" label="系统" width="120" />
        <el-table-column prop="message" label="结果信息" min-width="220" show-overflow-tooltip />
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

    <el-dialog title="登录日志详情" :visible.sync="detailVisible" width="640px">
      <div v-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="账号">{{ detail.username }}</el-descriptions-item>
          <el-descriptions-item label="行为类型">{{ detail.actionTypeText || "-" }}</el-descriptions-item>
          <el-descriptions-item label="结果">{{ detail.loginStatusText }}</el-descriptions-item>
          <el-descriptions-item label="IP">{{ detail.ip || "-" }}</el-descriptions-item>
          <el-descriptions-item label="浏览器">{{ detail.browser || "-" }}</el-descriptions-item>
          <el-descriptions-item label="操作系统">{{ detail.os || "-" }}</el-descriptions-item>
          <el-descriptions-item label="发生时间">{{ detail.loginTime || "-" }}</el-descriptions-item>
          <el-descriptions-item label="结果信息" :span="2">{{ detail.message || "-" }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <span slot="footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { exportLoginLogs, getLoginLogDetail, getLoginLogs } from "@/api/login-log";
import { downloadBlob } from "@/utils/download";

const defaultQueryParams = () => ({
  current: 1,
  size: 10,
  username: "",
  loginStatus: "",
  actionType: "",
  ip: "",
  message: "",
  loginTimeRange: []
});

export default {
  name: "SystemLoginLog",
  data() {
    return {
      loading: false,
      exporting: false,
      detailVisible: false,
      tableData: [],
      total: 0,
      detail: null,
      filterExpanded: false,
      queryParams: defaultQueryParams()
    };
  },
  created() {
    this.fetchData();
  },
  computed: {
    activeFilterCount() {
      const fields = [
        this.queryParams.username,
        this.queryParams.actionType,
        this.queryParams.loginStatus,
        this.queryParams.ip,
        this.queryParams.message
      ];
      const textCount = fields.filter((item) => String(item || "").trim()).length;
      const timeCount = (this.queryParams.loginTimeRange || []).length ? 1 : 0;
      return textCount + timeCount;
    }
  },
  methods: {
    async fetchData() {
      this.loading = true;
      try {
        const response = await getLoginLogs(this.buildQueryParams(true));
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
    resolveActionTypeTag(actionType) {
      if (actionType === "REGISTER") {
        return "success";
      }
      if (actionType === "FORGOT_PASSWORD") {
        return "warning";
      }
      if (actionType === "UPDATE_PASSWORD") {
        return "info";
      }
      return "";
    },
    async handleViewDetail(row) {
      const response = await getLoginLogDetail(row.id);
      this.detail = response.data;
      this.detailVisible = true;
    },
    async handleExport() {
      this.exporting = true;
      try {
        const blob = await exportLoginLogs(this.buildQueryParams(false));
        downloadBlob(blob, `登录日志-${new Date().getTime()}.csv`);
      } finally {
        this.exporting = false;
      }
    },
    buildQueryParams(includePage = true) {
      const { loginTimeRange, ...source } = this.queryParams;
      const [startTime, endTime] = loginTimeRange || [];
      const params = {};
      if (includePage) {
        params.current = source.current;
        params.size = source.size;
      }
      ["username", "actionType", "loginStatus", "ip", "message"].forEach((key) => {
        if (source[key]) {
          params[key] = source[key];
        }
      });
      if (startTime) {
        params.startTime = startTime;
      }
      if (endTime) {
        params.endTime = endTime;
      }
      return params;
    }
  }
};
</script>

<style scoped>
.login-log-page-card {
  padding: 20px;
}

.login-log-filter-panel {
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

.login-log-filter-form .el-form-item {
  margin: 0;
}

.login-log-filter-form /deep/ .el-form-item__label {
  padding-bottom: 6px;
  color: #44566c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.login-log-filter-form /deep/ .el-input,
.login-log-filter-form /deep/ .el-select,
.login-log-filter-form /deep/ .el-date-editor {
  width: 100%;
}

.login-log-filter-form /deep/ .el-input__inner {
  height: 38px;
  border-color: #d9e5f1;
  border-radius: 10px;
  background-color: #fff;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}

.login-log-filter-form /deep/ .el-input__inner:focus {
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
