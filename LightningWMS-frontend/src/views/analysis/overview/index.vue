<template>
  <div class="page-container analysis-page">
    <div class="page-header">
      <div>
        <h1 class="page-title">分析看板</h1>
      </div>
      <div class="header-actions">
        <el-button
          type="success"
          icon="el-icon-magic-stick"
          :loading="aiLoading"
          @click="handleGenerateAiReport"
        >
          {{ aiReport ? "重新AI分析" : "AI分析" }}
        </el-button>
<!--        <el-button type="primary" icon="el-icon-refresh" @click="fetchData">刷新数据</el-button>-->
      </div>
    </div>

    <section class="page-card overview-shell">
      <div class="overview-copy">
        <div class="overview-kicker">运营概览</div>
        <h2>数据看板</h2>
        <p>
          当前看板围绕库存预警、订单状态、出入库节奏与经营收支展开。
        </p>
        <div class="overview-tags">
          <span class="overview-tag">
            预警商品
            <strong>{{ warningAlertCount }}</strong>
          </span>
          <span class="overview-tag">
            今日净额
            <strong>{{ formatSignedCurrency(todayNetAmount) }}</strong>
          </span>
          <span class="overview-tag">
            7日库存净流量
            <strong>{{ formatSigned(flowBalance) }}</strong>
          </span>
          <span class="overview-tag">
            今日入库流水
            <strong>{{ alertSummary.todayInboundRecordCount || 0 }}</strong>
          </span>
        </div>
      </div>

      <div class="finance-grid">
        <article
          v-for="item in financeCards"
          :key="item.label"
          class="finance-card"
          :class="`finance-card--${item.tone}`"
        >
          <div class="finance-card__label">{{ item.label }}</div>
          <div class="finance-card__value">{{ item.value }}</div>
          <div class="finance-card__desc">{{ item.desc }}</div>
        </article>
      </div>
    </section>

    <section class="insight-grid">
      <article class="page-card insight-card">
        <div class="insight-card__kicker">重点风险商品</div>
        <h3>{{ topWarningProduct ? topWarningProduct.productName : "暂无高风险商品" }}</h3>
        <p v-if="topWarningProduct">
          当前位于 {{ topWarningProduct.locationCode || "-" }}，可用库存
          {{ formatQuantity(topWarningProduct.qtyAvailable) }}，安全库存
          {{ formatQuantity(topWarningProduct.safetyStock) }}，状态为 {{ topWarningProduct.warningText }}。
        </p>
        <p v-else>当前没有进入重点预警的商品，库存风险处于平稳区间。</p>
      </article>

      <article class="page-card insight-card">
        <div class="insight-card__kicker">当前订单堵点</div>
        <h3>{{ dominantOrderStatus.name }}</h3>
        <p>
          当前数量最高的订单状态为
          <strong>{{ dominantOrderStatus.name }}</strong>，共
          <strong>{{ dominantOrderStatus.value }}</strong> 单，建议优先关注该环节处理效率。
        </p>
      </article>

      <article class="page-card insight-card">
        <div class="insight-card__kicker">最近库存动作</div>
        <h3>{{ latestRecord ? latestRecord.bizTypeText : "暂无库存流水" }}</h3>
        <p v-if="latestRecord">
          {{ latestRecord.productName }} 于 {{ latestRecord.locationCode || "-" }} 发生
          {{ latestRecord.changeTypeText || latestRecord.bizTypeText }}，变更量
          {{ formatSigned(latestRecord.qtyChange) }}。
        </p>
        <p v-else>近期没有新的库存流水记录。</p>
      </article>
    </section>

    <section class="page-card ai-panel" v-loading="aiLoading">
      <div class="ai-panel__header">
        <div>
          <div class="ai-panel__kicker">AI 经营助手</div>
          <h3>基于当前看板数据生成经营建议</h3>
          <p>AI 会围绕库存风险、履约堵点和经营收支做归纳，提供辅助建议</p>
        </div>
        <div v-if="aiReport" class="ai-panel__meta">
          <el-tag :type="riskTagType" size="small">{{ riskTextMap[aiReport.riskLevel] || "中等风险" }}</el-tag>
          <span>{{ formatDateTime(aiReport.generatedAt) }}</span>
        </div>
      </div>

      <div v-if="aiReport" class="ai-content">
        <section class="ai-summary">
          <div class="ai-summary__label">AI 总结</div>
          <p>{{ aiReport.summary }}</p>
        </section>

        <div class="ai-grid">
          <section class="ai-block">
            <h4>核心发现</h4>
            <ul>
              <li v-for="(item, index) in aiReport.coreFindings" :key="`finding-${index}`">{{ item }}</li>
            </ul>
          </section>

          <section class="ai-block">
            <h4>库存建议</h4>
            <ul>
              <li v-for="(item, index) in aiReport.inventorySuggestions" :key="`inventory-${index}`">{{ item }}</li>
            </ul>
          </section>

          <section class="ai-block">
            <h4>履约建议</h4>
            <ul>
              <li v-for="(item, index) in aiReport.orderSuggestions" :key="`order-${index}`">{{ item }}</li>
            </ul>
          </section>

          <section class="ai-block">
            <h4>收支建议</h4>
            <ul>
              <li v-for="(item, index) in aiReport.financeSuggestions" :key="`finance-${index}`">{{ item }}</li>
            </ul>
          </section>
        </div>

        <section class="ai-role-actions">
          <h4>分角色执行建议</h4>
          <div class="role-action-grid">
            <article
              v-for="(roleAction, index) in aiReport.roleActions"
              :key="`role-${index}`"
              class="role-action-card"
            >
              <div class="role-action-card__title">{{ roleAction.roleName }}</div>
              <ul>
                <li v-for="(item, actionIndex) in roleAction.actions" :key="`role-${index}-action-${actionIndex}`">
                  {{ item }}
                </li>
              </ul>
            </article>
          </div>
        </section>

        <section v-if="aiReport.notes && aiReport.notes.length" class="ai-notes">
          <h4>补充说明</h4>
          <ul>
            <li v-for="(item, index) in aiReport.notes" :key="`note-${index}`">{{ item }}</li>
          </ul>
        </section>
      </div>

      <el-empty
        v-else
        description="点击 AI分析 后，系统会基于当前看板数据生成一份经营建议。"
        :image-size="88"
      />
    </section>

    <div class="stats-grid">
      <article v-for="item in summaryCards" :key="item.label" class="page-card metric-card">
        <div class="metric-card__label">{{ item.label }}</div>
        <div class="metric-card__value">{{ item.value }}</div>
        <div class="metric-card__desc">{{ item.desc }}</div>
      </article>
    </div>

    <section class="chart-grid">
      <analysis-chart-card
        title="近 7 日入出库数量趋势"
        desc="观察每日入库量和出库量的变化，判断仓内节奏是否稳定。"
        :option="trendChartOption"
        :height="320"
      >
        <template #extra>
          <div class="panel-stat">
            <span>7日净流量</span>
            <strong>{{ formatSigned(flowBalance) }}</strong>
          </div>
        </template>
      </analysis-chart-card>

      <analysis-chart-card
        title="近 7 日收支趋势"
        desc="把销售收入和采购支出放在同一时间轴上，快速看清当天与近期净额变化。"
        :option="financeChartOption"
        :height="320"
      >
        <template #extra>
          <div class="panel-stat danger">
            <span>7日净额</span>
            <strong>{{ formatSignedCurrency(sevenDayNetAmount) }}</strong>
          </div>
        </template>
      </analysis-chart-card>

      <analysis-chart-card
        title="库存风险分布"
        desc="展示正常、低库存、缺货商品比例，帮助判断预警压力。"
        :option="warningChartOption"
        :height="300"
      />

      <analysis-chart-card
        title="订单状态分布"
        desc="对比各状态订单数量，快速识别当前履约堵点。"
        :option="orderStatusChartOption"
        :height="300"
      />
    </section>

    <section class="table-grid">
      <section class="page-card table-panel">
        <div class="table-panel__header">
          <div>
            <div class="table-panel__kicker">风险商品</div>
            <h3>库存预警明细</h3>
          </div>
          <el-tag size="small" type="warning">按风险排序</el-tag>
        </div>
        <el-table :data="warningProducts" border stripe size="mini" max-height="360">
          <el-table-column prop="productName" label="商品名称" min-width="160" />
          <el-table-column prop="locationCode" label="库位" min-width="110" />
          <el-table-column label="可用库存" min-width="100">
            <template slot-scope="scope">
              {{ formatQuantity(scope.row.qtyAvailable) }}
            </template>
          </el-table-column>
          <el-table-column label="安全库存" min-width="100">
            <template slot-scope="scope">
              {{ formatQuantity(scope.row.safetyStock) }}
            </template>
          </el-table-column>
          <el-table-column prop="warningText" label="风险状态" min-width="110" />
        </el-table>
      </section>

      <section class="page-card table-panel">
        <div class="table-panel__header">
          <div>
            <div class="table-panel__kicker">库存流水</div>
            <h3>最近库存记录</h3>
          </div>
          <el-tag size="small" type="info">最近 8 条</el-tag>
        </div>
        <el-table :data="recentRecords" border stripe size="mini" max-height="360">
          <el-table-column prop="recordNo" label="流水号" min-width="155" />
          <el-table-column prop="bizTypeText" label="业务类型" min-width="90" />
          <el-table-column prop="bizNo" label="业务单号" min-width="150" />
          <el-table-column prop="productName" label="商品名称" min-width="150" />
          <el-table-column prop="locationCode" label="库位" min-width="90" />
          <el-table-column label="变更量" min-width="90">
            <template slot-scope="scope">
              <span :class="['qty-change', Number(scope.row.qtyChange || 0) >= 0 ? 'positive' : 'negative']">
                {{ formatSigned(scope.row.qtyChange) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="operateTime" label="时间" min-width="160" />
        </el-table>
      </section>
    </section>
  </div>
</template>

<script>
import AnalysisChartCard from "@/components/AnalysisChartCard.vue";
import { generateAiAnalysisReport, getAnalysisOverview } from "@/api/dashboard";

const warningColorMap = {
  正常: "#34d399",
  低库存: "#f59e0b",
  缺货: "#ef4444"
};
const AI_REPORT_CACHE_KEY = "lightningwms.analysis.aiReport";

export default {
  name: "AnalysisOverviewPage",
  components: {
    AnalysisChartCard
  },
  data() {
    return {
      summaryCards: [],
      alertSummary: {},
      financeSummary: {},
      warningDistribution: [],
      orderStatusDistribution: [],
      trendPoints: [],
      warningProducts: [],
      recentRecords: [],
      aiLoading: false,
      aiReport: null,
      riskTextMap: {
        LOW: "低风险",
        MEDIUM: "中等风险",
        HIGH: "高风险"
      }
    };
  },
  computed: {
    warningAlertCount() {
      return Number(this.alertSummary.lowStockCount || 0) + Number(this.alertSummary.outOfStockCount || 0);
    },
    flowBalance() {
      return (this.trendPoints || []).reduce((total, item) => {
        return total + Number(item.inboundQty || 0) - Number(item.outboundQty || 0);
      }, 0);
    },
    todayNetAmount() {
      return Number(this.financeSummary.todayIncomeAmount || 0) - Number(this.financeSummary.todayExpenseAmount || 0);
    },
    sevenDayNetAmount() {
      return Number(this.financeSummary.sevenDayIncomeAmount || 0) - Number(this.financeSummary.sevenDayExpenseAmount || 0);
    },
    financeCards() {
      return [
        {
          label: "今日收入",
          value: this.formatCurrency(this.financeSummary.todayIncomeAmount),
          desc: "今日销售订单金额汇总",
          tone: "income"
        },
        {
          label: "今日支出",
          value: this.formatCurrency(this.financeSummary.todayExpenseAmount),
          desc: "今日采购单金额汇总",
          tone: "expense"
        },
        {
          label: "7日收入",
          value: this.formatCurrency(this.financeSummary.sevenDayIncomeAmount),
          desc: "近 7 日累计销售收入",
          tone: "income-soft"
        },
        {
          label: "7日支出",
          value: this.formatCurrency(this.financeSummary.sevenDayExpenseAmount),
          desc: "近 7 日累计采购支出",
          tone: "expense-soft"
        }
      ];
    },
    dominantOrderStatus() {
      if (!this.orderStatusDistribution.length) {
        return { name: "暂无订单状态数据", value: 0 };
      }
      return [...this.orderStatusDistribution].sort((left, right) => right.value - left.value)[0];
    },
    topWarningProduct() {
      return this.warningProducts.length ? this.warningProducts[0] : null;
    },
    latestRecord() {
      return this.recentRecords.length ? this.recentRecords[0] : null;
    },
    riskTagType() {
      if (!this.aiReport) {
        return "info";
      }
      if (this.aiReport.riskLevel === "HIGH") {
        return "danger";
      }
      if (this.aiReport.riskLevel === "LOW") {
        return "success";
      }
      return "warning";
    },
    trendChartOption() {
      return {
        color: ["#0d9488", "#3b82f6"],
        tooltip: {
          trigger: "axis"
        },
        legend: {
          top: 0
        },
        grid: {
          left: 20,
          right: 20,
          top: 42,
          bottom: 20,
          containLabel: true
        },
        xAxis: {
          type: "category",
          boundaryGap: false,
          data: this.trendPoints.map((item) => item.date.slice(5)),
          axisLine: {
            lineStyle: {
              color: "#d4dbe4"
            }
          },
          axisLabel: {
            color: "#64748b"
          }
        },
        yAxis: {
          type: "value",
          minInterval: 1,
          name: "数量",
          nameTextStyle: {
            color: "#64748b"
          },
          axisLine: {
            show: false
          },
          splitLine: {
            lineStyle: {
              color: "#eef2f7"
            }
          },
          axisLabel: {
            color: "#64748b"
          }
        },
        series: [
          {
            name: "入库数量",
            type: "line",
            smooth: true,
            symbolSize: 8,
            lineStyle: {
              width: 3
            },
            areaStyle: {
              color: "rgba(13, 148, 136, 0.12)"
            },
            data: this.trendPoints.map((item) => Number(item.inboundQty || 0))
          },
          {
            name: "出库数量",
            type: "line",
            smooth: true,
            symbolSize: 8,
            lineStyle: {
              width: 3
            },
            areaStyle: {
              color: "rgba(59, 130, 246, 0.12)"
            },
            data: this.trendPoints.map((item) => Number(item.outboundQty || 0))
          }
        ]
      };
    },
    financeChartOption() {
      return {
        color: ["#10b981", "#f97316"],
        tooltip: {
          trigger: "axis"
        },
        legend: {
          top: 0
        },
        grid: {
          left: 20,
          right: 20,
          top: 42,
          bottom: 20,
          containLabel: true
        },
        xAxis: {
          type: "category",
          data: this.trendPoints.map((item) => item.date.slice(5)),
          axisLine: {
            lineStyle: {
              color: "#d4dbe4"
            }
          },
          axisLabel: {
            color: "#64748b"
          }
        },
        yAxis: {
          type: "value",
          name: "金额",
          nameTextStyle: {
            color: "#64748b"
          },
          axisLine: {
            show: false
          },
          splitLine: {
            lineStyle: {
              color: "#eef2f7"
            }
          },
          axisLabel: {
            color: "#64748b"
          }
        },
        series: [
          {
            name: "收入",
            type: "bar",
            barMaxWidth: 20,
            itemStyle: {
              borderRadius: [8, 8, 0, 0]
            },
            data: this.trendPoints.map((item) => Number(item.incomeAmount || 0))
          },
          {
            name: "支出",
            type: "bar",
            barMaxWidth: 20,
            itemStyle: {
              borderRadius: [8, 8, 0, 0]
            },
            data: this.trendPoints.map((item) => Number(item.expenseAmount || 0))
          }
        ]
      };
    },
    warningChartOption() {
      const total = this.warningDistribution.reduce((sum, item) => sum + Number(item.value || 0), 0);
      return {
        color: this.warningDistribution.map((item) => warningColorMap[item.name] || "#94a3b8"),
        tooltip: {
          trigger: "item"
        },
        graphic: [
          {
            type: "text",
            left: "center",
            top: "39%",
            style: {
              text: `${total}\nSKU`,
              textAlign: "center",
              fill: "#1f2937",
              font: "700 24px Microsoft YaHei"
            }
          }
        ],
        series: [
          {
            type: "pie",
            radius: ["52%", "74%"],
            center: ["50%", "46%"],
            label: {
              color: "#475569",
              formatter: "{b}\n{d}%"
            },
            labelLine: {
              lineStyle: {
                color: "#cbd5e1"
              }
            },
            itemStyle: {
              borderColor: "#ffffff",
              borderWidth: 5
            },
            data: this.warningDistribution
          }
        ]
      };
    },
    orderStatusChartOption() {
      return {
        tooltip: {
          trigger: "axis",
          axisPointer: {
            type: "shadow"
          }
        },
        grid: {
          left: 20,
          right: 24,
          top: 16,
          bottom: 20,
          containLabel: true
        },
        xAxis: {
          type: "value",
          minInterval: 1,
          axisLine: {
            lineStyle: {
              color: "#d4dbe4"
            }
          },
          splitLine: {
            lineStyle: {
              color: "#eef2f7"
            }
          },
          axisLabel: {
            color: "#64748b"
          }
        },
        yAxis: {
          type: "category",
          data: this.orderStatusDistribution.map((item) => item.name),
          axisLine: {
            lineStyle: {
              color: "#d4dbe4"
            }
          },
          axisTick: {
            show: false
          },
          axisLabel: {
            color: "#475569"
          }
        },
        series: [
          {
            type: "bar",
            barWidth: 18,
            data: this.orderStatusDistribution.map((item) => ({
              value: item.value,
              itemStyle: {
                borderRadius: [0, 10, 10, 0],
                color: {
                  type: "linear",
                  x: 0,
                  y: 0,
                  x2: 1,
                  y2: 0,
                  colorStops: [
                    { offset: 0, color: "#14b8a6" },
                    { offset: 1, color: "#0ea5e9" }
                  ]
                }
              }
            })),
            label: {
              show: true,
              position: "right",
              color: "#334155"
            }
          }
        ]
      };
    }
  },
  async created() {
    this.restoreAiReportCache();
    await this.fetchData();
  },
  methods: {
    async fetchData() {
      const response = await getAnalysisOverview();
      const data = response.data || {};
      this.summaryCards = data.summaryCards || [];
      this.alertSummary = data.alertSummary || {};
      this.financeSummary = data.financeSummary || {};
      this.warningDistribution = data.warningDistribution || [];
      this.orderStatusDistribution = data.orderStatusDistribution || [];
      this.trendPoints = data.trendPoints || [];
      this.warningProducts = data.warningProducts || [];
      this.recentRecords = data.recentRecords || [];
    },
    async handleGenerateAiReport() {
      this.aiLoading = true;
      try {
        const response = await generateAiAnalysisReport();
        const report = response.data || null;
        this.aiReport = report;
        this.cacheAiReport(report);
      } finally {
        this.aiLoading = false;
      }
    },
    restoreAiReportCache() {
      if (typeof window === "undefined" || !window.sessionStorage) {
        return;
      }
      try {
        const cachedReport = window.sessionStorage.getItem(AI_REPORT_CACHE_KEY);
        if (cachedReport) {
          this.aiReport = JSON.parse(cachedReport);
        }
      } catch (error) {
        window.sessionStorage.removeItem(AI_REPORT_CACHE_KEY);
      }
    },
    cacheAiReport(report) {
      if (typeof window === "undefined" || !window.sessionStorage) {
        return;
      }
      try {
        if (report) {
          window.sessionStorage.setItem(AI_REPORT_CACHE_KEY, JSON.stringify(report));
        } else {
          window.sessionStorage.removeItem(AI_REPORT_CACHE_KEY);
        }
      } catch (error) {
        window.sessionStorage.removeItem(AI_REPORT_CACHE_KEY);
      }
    },
    formatQuantity(value) {
      const number = Number(value || 0);
      return Number.isInteger(number) ? `${number}` : number.toFixed(3).replace(/\.?0+$/, "");
    },
    formatSigned(value) {
      const number = Number(value || 0);
      const prefix = number > 0 ? "+" : "";
      return `${prefix}${this.formatQuantity(number)}`;
    },
    formatCurrency(value) {
      const amount = Number(value || 0);
      return `￥${amount.toLocaleString("zh-CN", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
      })}`;
    },
    formatSignedCurrency(value) {
      const amount = Number(value || 0);
      const prefix = amount > 0 ? "+" : "";
      return `${prefix}${this.formatCurrency(amount)}`;
    },
    formatDateTime(value) {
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
.analysis-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.overview-shell {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(360px, 1fr);
  gap: 18px;
  padding: 24px;
  background:
    radial-gradient(circle at top right, rgba(13, 148, 136, 0.08), transparent 28%),
    linear-gradient(180deg, #ffffff 0%, #f8fbfd 100%);
  border: 1px solid #e7edf3;
}

.overview-kicker,
.insight-card__kicker,
.table-panel__kicker {
  margin-bottom: 8px;
  color: var(--brand-dark);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.overview-copy h2 {
  margin: 0;
  font-size: 28px;
  line-height: 1.3;
}

.overview-copy p {
  margin: 14px 0 0;
  color: var(--text-sub);
  line-height: 1.8;
}

.overview-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 22px;
}

.overview-tag {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  border-radius: 999px;
  background: #f3fbfa;
  border: 1px solid rgba(13, 148, 136, 0.14);
  color: #475569;
  font-size: 13px;
}

.overview-tag strong {
  color: #0f172a;
  font-size: 14px;
}

.finance-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.finance-card {
  padding: 18px;
  border-radius: 16px;
  border: 1px solid #edf2f7;
  background: #ffffff;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.7);
}

.finance-card--income {
  background: linear-gradient(180deg, #ecfdf5 0%, #ffffff 100%);
}

.finance-card--expense {
  background: linear-gradient(180deg, #fff7ed 0%, #ffffff 100%);
}

.finance-card--income-soft {
  background: linear-gradient(180deg, #f0fdfa 0%, #ffffff 100%);
}

.finance-card--expense-soft {
  background: linear-gradient(180deg, #fffaf4 0%, #ffffff 100%);
}

.finance-card__label {
  color: #64748b;
  font-size: 13px;
}

.finance-card__value {
  margin: 12px 0 8px;
  font-size: 26px;
  font-weight: 700;
  color: #0f172a;
}

.finance-card__desc {
  color: #94a3b8;
  font-size: 12px;
  line-height: 1.6;
}

.insight-grid,
.ai-grid,
.stats-grid,
.table-grid {
  display: grid;
  gap: 16px;
}

.ai-panel {
  padding: 22px;
  border: 1px solid #e8eef4;
}

.ai-panel__header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.ai-panel__kicker {
  margin-bottom: 8px;
  color: var(--brand-dark);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.ai-panel__header h3 {
  margin: 0;
  font-size: 20px;
}

.ai-panel__header p {
  margin: 8px 0 0;
  color: var(--text-sub);
  line-height: 1.8;
}

.ai-panel__meta {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #64748b;
  font-size: 12px;
}

.ai-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.ai-summary {
  padding: 18px;
  border-radius: 14px;
  background: linear-gradient(180deg, #f3fbfa 0%, #ffffff 100%);
  border: 1px solid rgba(13, 148, 136, 0.14);
}

.ai-summary__label {
  margin-bottom: 8px;
  color: var(--brand-dark);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.ai-summary p {
  margin: 0;
  color: #334155;
  line-height: 1.9;
}

.ai-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.ai-block,
.role-action-card,
.ai-notes {
  padding: 18px;
  border-radius: 14px;
  border: 1px solid #edf2f7;
  background: #ffffff;
}

.ai-block h4,
.ai-role-actions h4,
.ai-notes h4 {
  margin: 0 0 12px;
  font-size: 16px;
}

.ai-block ul,
.role-action-card ul,
.ai-notes ul {
  margin: 0;
  padding-left: 18px;
  color: #475569;
  line-height: 1.9;
}

.ai-role-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.role-action-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.role-action-card__title {
  margin-bottom: 10px;
  color: #0f172a;
  font-size: 15px;
  font-weight: 700;
}

.insight-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.insight-card {
  padding: 20px;
  border: 1px solid #edf2f7;
}

.insight-card h3 {
  margin: 0 0 10px;
  font-size: 20px;
}

.insight-card p {
  margin: 0;
  color: var(--text-sub);
  line-height: 1.8;
}

.stats-grid {
  grid-template-columns: repeat(6, minmax(0, 1fr));
}

.metric-card {
  padding: 18px;
  border: 1px solid #edf2f7;
}

.metric-card__label {
  color: #64748b;
  font-size: 13px;
}

.metric-card__value {
  margin: 12px 0 8px;
  font-size: 28px;
  font-weight: 700;
  color: #0f172a;
}

.metric-card__desc {
  color: #94a3b8;
  font-size: 12px;
  line-height: 1.7;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.panel-stat {
  display: inline-flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  color: #64748b;
  font-size: 12px;
}

.panel-stat strong {
  color: #0f172a;
  font-size: 18px;
}

.panel-stat.danger strong {
  color: #ea580c;
}

.table-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.table-panel {
  padding: 20px;
}

.table-panel__header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.table-panel__header h3 {
  margin: 2px 0 0;
  font-size: 18px;
}

.qty-change.positive {
  color: #059669;
  font-weight: 600;
}

.qty-change.negative {
  color: #dc2626;
  font-weight: 600;
}

@media (max-width: 1360px) {
  .overview-shell,
  .insight-grid,
  .ai-grid,
  .role-action-grid,
  .chart-grid,
  .table-grid {
    grid-template-columns: 1fr;
  }

  .stats-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .page-header {
    flex-direction: column;
    align-items: stretch;
  }

  .header-actions {
    justify-content: flex-start;
    flex-wrap: wrap;
  }

  .finance-grid,
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
