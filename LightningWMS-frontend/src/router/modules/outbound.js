import Layout from "@/layout";

export default {
  path: "/outbound",
  component: Layout,
  redirect: "/outbound/task",
  meta: {
    title: "拣货出库",
    icon: "el-icon-truck"
  },
  children: [
    {
      path: "task",
      name: "OutboundTask",
      component: () => import("@/views/outbound/task/index.vue"),
      meta: {
        title: "拣货任务"
      }
    }
  ]
};

