<template>
  <div class="page-container">
    <h1 class="page-title">工作台</h1>

    <div class="stats-grid">
      <StatCard
        v-for="item in cards"
        :key="item.label"
        :label="item.label"
        :value="item.value"
        :desc="item.desc"
      />
    </div>

    <div class="content-grid">
      <section class="page-card board-card">
        <div class="board-header">
          <h2>待处理事项</h2>
          <el-tag size="small" type="success">实时统计</el-tag>
        </div>
        <el-timeline v-if="todoList.length">
          <el-timeline-item
            v-for="item in todoList"
            :key="`${item.title}-${item.time || ''}`"
            :timestamp="formatTime(item.time)"
            :type="item.type"
          >
            {{ item.title }}
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="当前暂无待处理事项" :image-size="90" />
      </section>

      <div class="side-column">
        <section class="page-card quick-card">
          <div class="board-header">
            <h2>快速入口</h2>
          </div>
          <div class="quick-actions">
            <el-button v-permission="['system:user:view']" type="primary" plain @click="$router.push('/system/user')">用户管理</el-button>
            <el-button
              v-permission="['product:goods:view']"
              type="success"
              plain
              @click="$router.push('/product/goods')"
            >
              商品管理
            </el-button>
            <el-button
              v-permission="['inventory:stock:view']"
              type="warning"
              plain
              @click="$router.push('/inventory/stock')"
            >
              库存总览
            </el-button>
            <el-button
              v-permission="['outbound:task:view']"
              type="info"
              plain
              @click="$router.push('/outbound/task')"
            >
              拣货任务
            </el-button>
          </div>
        </section>

        <section v-if="isAdmin" class="page-card recent-card">
          <div class="board-header">
            <h2>最近日志</h2>
            <el-tag size="small" type="warning">管理员</el-tag>
          </div>

          <div class="recent-group">
            <div class="recent-group__title">最近操作</div>
            <div v-if="recentLogs.operateLogs.length" class="recent-list">
              <div v-for="(item, index) in recentLogs.operateLogs" :key="`operate-${index}`" class="recent-item">
                <div class="recent-item__main">
                  <div class="recent-item__title">{{ item.title }}</div>
                  <div class="recent-item__desc">{{ item.description }}</div>
                </div>
                <div class="recent-item__side">
                  <el-tag size="mini" :type="item.tagType || 'info'">{{ item.tag }}</el-tag>
                  <span>{{ formatTime(item.time) }}</span>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无操作日志" :image-size="60" />
          </div>

          <div class="recent-group">
            <div class="recent-group__title">最近登录</div>
            <div v-if="recentLogs.loginLogs.length" class="recent-list">
              <div v-for="(item, index) in recentLogs.loginLogs" :key="`login-${index}`" class="recent-item">
                <div class="recent-item__main">
                  <div class="recent-item__title">{{ item.title }}</div>
                  <div class="recent-item__desc">{{ item.description }}</div>
                </div>
                <div class="recent-item__side">
                  <el-tag size="mini" :type="item.tagType || 'info'">{{ item.tag }}</el-tag>
                  <span>{{ formatTime(item.time) }}</span>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无登录日志" :image-size="60" />
          </div>
        </section>
      </div>
    </div>
  </div>
</template>

<script>
import StatCard from "@/components/StatCard.vue";
import { getDashboardOverview, getDashboardRecentLogs, getDashboardTodo } from "@/api/dashboard";
import { hasAnyRole, ROLE_CODES } from "@/utils/role";

export default {
  name: "DashboardPage",
  components: {
    StatCard
  },
  data() {
    return {
      roleCodes: ROLE_CODES,
      cards: [],
      todoList: [],
      recentLogs: {
        operateLogs: [],
        loginLogs: []
      }
    };
  },
  computed: {
    isAdmin() {
      const roles = (this.$store.state.user.userInfo && this.$store.state.user.userInfo.roles) || [];
      return hasAnyRole([ROLE_CODES.ADMIN], roles);
    }
  },
  async created() {
    await this.initializePage();
  },
  methods: {
    async initializePage() {
      const requests = [
        getDashboardOverview(),
        getDashboardTodo()
      ];
      if (this.isAdmin) {
        requests.push(getDashboardRecentLogs());
      }
      const [overviewResponse, todoResponse, recentLogsResponse] = await Promise.all(requests);
      this.cards = overviewResponse.data || [];
      this.todoList = todoResponse.data || [];
      if (this.isAdmin) {
        this.recentLogs = recentLogsResponse.data || { operateLogs: [], loginLogs: [] };
      }
    },
    formatTime(value) {
      if (!value) {
        return "-";
      }
      const date = new Date(value);
      if (Number.isNaN(date.getTime())) {
        return value;
      }
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const day = String(date.getDate()).padStart(2, "0");
      const hours = String(date.getHours()).padStart(2, "0");
      const minutes = String(date.getMinutes()).padStart(2, "0");
      return `${month}-${day} ${hours}:${minutes}`;
    }
  }
};
</script>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.content-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 16px;
  margin-top: 20px;
}

.side-column {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.board-card,
.quick-card,
.recent-card {
  padding: 20px;
}

.board-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.board-header h2 {
  margin: 0;
  font-size: 18px;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  gap: 12px;
}

.quick-actions :deep(.el-button) {
  width: 100%;
  margin-left: 0;
}

.quick-actions :deep(.el-button + .el-button) {
  margin-left: 0;
}

.recent-group + .recent-group {
  margin-top: 18px;
}

.recent-group__title {
  margin-bottom: 10px;
  color: #606266;
  font-size: 13px;
  font-weight: 600;
}

.recent-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.recent-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border-radius: 10px;
  background: #f8fafc;
}

.recent-item__main {
  min-width: 0;
}

.recent-item__title {
  color: #1f2937;
  font-size: 13px;
  font-weight: 600;
}

.recent-item__desc {
  margin-top: 4px;
  color: #6b7280;
  font-size: 12px;
  line-height: 1.4;
  word-break: break-all;
}

.recent-item__side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
  color: #909399;
  font-size: 12px;
  white-space: nowrap;
}

@media (max-width: 960px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
