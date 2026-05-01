import Layout from "@/layout";
import { ROLE_CODES } from "@/utils/role";

export default {
  path: "/outbound",
  component: Layout,
  redirect: "/outbound/task",
  meta: {
    title: "拣货出库",
    icon: "el-icon-truck",
    roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PICKER]
  },
  children: [
    {
      path: "task",
      name: "OutboundTask",
      component: () => import("@/views/outbound/task/index.vue"),
      meta: {
        title: "拣货任务",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PICKER]
      }
    },
    {
      path: "review",
      name: "OutboundReview",
      component: () => import("@/views/outbound/review/index.vue"),
      meta: {
        title: "出库复核",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER]
      }
    },
    {
      path: "record",
      name: "OutboundRecord",
      component: () => import("@/views/outbound/record/index.vue"),
      meta: {
        title: "出库记录",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PICKER]
      }
    }
  ]
};
