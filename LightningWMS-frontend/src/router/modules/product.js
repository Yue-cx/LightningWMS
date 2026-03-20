import Layout from "@/layout";

export default {
  path: "/product",
  component: Layout,
  redirect: "/product/goods",
  meta: {
    title: "商品中心",
    icon: "el-icon-goods"
  },
  children: [
    {
      path: "goods",
      name: "ProductGoods",
      component: () => import("@/views/product/goods/index.vue"),
      meta: {
        title: "商品档案"
      }
    }
  ]
};

