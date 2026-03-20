import Layout from "@/layout";

export default {
  path: "/purchase",
  component: Layout,
  redirect: "/purchase/order",
  meta: {
    title: "采购入库",
    icon: "el-icon-document"
  },
  children: [
    {
      path: "order",
      name: "PurchaseOrder",
      component: () => import("@/views/purchase/order/index.vue"),
      meta: {
        title: "采购单"
      }
    }
  ]
};

