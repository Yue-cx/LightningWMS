<template>
  <section class="page-card chart-card">
    <div class="chart-header">
      <div>
        <div class="chart-kicker">图表分析</div>
        <h3>{{ title }}</h3>
        <p v-if="desc">{{ desc }}</p>
      </div>
      <slot name="extra" />
    </div>
    <div ref="chartRef" class="chart-body" :style="{ height: normalizedHeight }" />
  </section>
</template>

<script>
import * as echarts from "echarts";

export default {
  name: "AnalysisChartCard",
  props: {
    title: {
      type: String,
      default: ""
    },
    desc: {
      type: String,
      default: ""
    },
    option: {
      type: Object,
      default: () => ({})
    },
    height: {
      type: [Number, String],
      default: 300
    }
  },
  data() {
    return {
      chartInstance: null
    };
  },
  computed: {
    normalizedHeight() {
      return typeof this.height === "number" ? `${this.height}px` : this.height;
    }
  },
  watch: {
    option: {
      deep: true,
      handler() {
        this.renderChart();
      }
    }
  },
  mounted() {
    this.initChart();
    window.addEventListener("resize", this.handleResize);
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleResize);
    if (this.chartInstance) {
      this.chartInstance.dispose();
      this.chartInstance = null;
    }
  },
  methods: {
    initChart() {
      if (!this.$refs.chartRef) {
        return;
      }
      this.chartInstance = echarts.init(this.$refs.chartRef);
      this.renderChart();
    },
    renderChart() {
      if (!this.chartInstance && this.$refs.chartRef) {
        this.chartInstance = echarts.init(this.$refs.chartRef);
      }
      if (!this.chartInstance) {
        return;
      }
      this.chartInstance.setOption(this.option || {}, true);
    },
    handleResize() {
      if (this.chartInstance) {
        this.chartInstance.resize();
      }
    }
  }
};
</script>

<style scoped>
.chart-card {
  padding: 20px;
  border-radius: 16px;
  border: 1px solid #e8eef4;
  background: linear-gradient(180deg, #ffffff 0%, #fafcfe 100%);
  box-shadow: 0 10px 28px rgba(15, 23, 42, 0.06);
}

.chart-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 16px;
}

.chart-kicker {
  margin-bottom: 8px;
  color: var(--brand-dark, #0f766e);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.chart-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-main, #1f2937);
}

.chart-header p {
  margin: 6px 0 0;
  color: var(--text-sub, #6b7280);
  font-size: 13px;
  line-height: 1.7;
}

.chart-body {
  min-height: 240px;
}
</style>
