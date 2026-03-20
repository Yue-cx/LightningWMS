import Layout from "@/layout";

export default {
  path: "/inventory",
  component: Layout,
  redirect: "/inventory/stock",
  meta: {
    title: "库位库存",
    icon: "el-icon-box"
  },
  children: [
    {
      path: "stock",
      name: "InventoryStock",
      component: () => import("@/views/inventory/stock/index.vue"),
      meta: {
        title: "库存总览"
      }
    }
  ]
};

