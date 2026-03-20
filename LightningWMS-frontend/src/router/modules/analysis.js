import Layout from "@/layout";

export default {
  path: "/analysis",
  component: Layout,
  redirect: "/analysis/overview",
  meta: {
    title: "数据分析",
    icon: "el-icon-pie-chart"
  },
  children: [
    {
      path: "overview",
      name: "AnalysisOverview",
      component: () => import("@/views/analysis/overview/index.vue"),
      meta: {
        title: "分析看板"
      }
    }
  ]
};

