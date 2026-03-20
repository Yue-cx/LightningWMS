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
          <el-tag size="small" type="warning">一期占位数据</el-tag>
        </div>
        <el-timeline>
          <el-timeline-item
            v-for="item in todoList"
            :key="item.title"
            :timestamp="item.time"
            :type="item.type"
          >
            {{ item.title }}
          </el-timeline-item>
        </el-timeline>
      </section>

      <section class="page-card quick-card">
        <div class="board-header">
          <h2>快速入口</h2>
        </div>
        <div class="quick-actions">
          <el-button type="primary" plain @click="$router.push('/system/user')">用户管理</el-button>
          <el-button type="success" plain @click="$router.push('/product/goods')">商品档案</el-button>
          <el-button type="warning" plain @click="$router.push('/inventory/stock')">库存总览</el-button>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
import StatCard from "@/components/StatCard.vue";
import { getDashboardOverview } from "@/api/dashboard";

const defaultCards = [
  { label: "待处理订单", value: 36, desc: "待分配、待拣货的订单总数" },
  { label: "低库存商品", value: 8, desc: "可用库存低于安全库存的商品数" },
  { label: "今日入库单", value: 12, desc: "今日已登记或待确认的入库单" },
  { label: "今日出库单", value: 19, desc: "今日已完成和待复核的出库单" }
];

export default {
  name: "DashboardPage",
  components: {
    StatCard
  },
  data() {
    return {
      cards: defaultCards,
      todoList: [
        { title: "采购单 PO20260320001 待审核", time: "09:10", type: "primary" },
        { title: "波次 WB20260320003 待下发", time: "10:25", type: "warning" },
        { title: "出库单 OB20260320006 待复核", time: "11:40", type: "success" }
      ]
    };
  },
  async created() {
    try {
      const response = await getDashboardOverview();
      const data = response.data || [];
      if (Array.isArray(data) && data.length) {
        this.cards = data;
      }
    } catch (error) {
      // 开发骨架阶段保留本地占位数据，接口连通后会自动替换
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

.board-card,
.quick-card {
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
  gap: 12px;
}
</style>

