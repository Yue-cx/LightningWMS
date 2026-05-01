import Layout from "@/layout";
import { ROLE_CODES } from "@/utils/role";

export default {
  path: "/order",
  component: Layout,
  redirect: "/order/list",
  meta: {
    title: "订单波次",
    icon: "el-icon-s-order",
    roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER]
  },
  children: [
    {
      path: "list",
      name: "OrderList",
      component: () => import("@/views/order/list/index.vue"),
      meta: {
        title: "订单列表",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER]
      }
    },
    {
      path: "wave",
      name: "OrderWave",
      component: () => import("@/views/order/wave/index.vue"),
      meta: {
        title: "波次管理",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER]
      }
    }
  ]
};
