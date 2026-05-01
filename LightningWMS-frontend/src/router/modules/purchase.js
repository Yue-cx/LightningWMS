import Layout from "@/layout";
import { ROLE_CODES } from "@/utils/role";

export default {
  path: "/purchase",
  component: Layout,
  redirect: "/purchase/order",
  meta: {
    title: "采购入库",
    icon: "el-icon-document",
    roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PURCHASER]
  },
  children: [
    {
      path: "order",
      name: "PurchaseOrder",
      component: () => import("@/views/purchase/order/index.vue"),
      meta: {
        title: "采购单",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PURCHASER]
      }
    }
  ]
};
