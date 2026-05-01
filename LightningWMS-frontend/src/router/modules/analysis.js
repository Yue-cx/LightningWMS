import Layout from "@/layout";
import { ROLE_CODES } from "@/utils/role";

export default {
  path: "/analysis",
  component: Layout,
  redirect: "/analysis/overview",
  meta: {
    title: "数据分析",
    icon: "el-icon-pie-chart",
    roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER]
  },
  children: [
    {
      path: "overview",
      name: "AnalysisOverview",
      component: () => import("@/views/analysis/overview/index.vue"),
      meta: {
        title: "分析看板",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER]
      }
    }
  ]
};
