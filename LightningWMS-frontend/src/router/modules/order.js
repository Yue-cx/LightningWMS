import Layout from "@/layout";

export default {
  path: "/order",
  component: Layout,
  redirect: "/order/list",
  meta: {
    title: "订单波次",
    icon: "el-icon-s-order"
  },
  children: [
    {
      path: "list",
      name: "OrderList",
      component: () => import("@/views/order/list/index.vue"),
      meta: {
        title: "订单列表"
      }
    }
  ]
};

