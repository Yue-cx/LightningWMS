import Layout from "@/layout";
import { ROLE_CODES } from "@/utils/role";

export default {
  path: "/product",
  component: Layout,
  redirect: "/product/goods",
  meta: {
    title: "商品中心",
    icon: "el-icon-goods",
    roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PURCHASER]
  },
  children: [
    {
      path: "category",
      name: "ProductCategory",
      component: () => import("@/views/product/category/index.vue"),
      meta: {
        title: "分类管理",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PURCHASER]
      }
    },
    {
      path: "goods",
      name: "ProductGoods",
      component: () => import("@/views/product/goods/index.vue"),
      meta: {
        title: "商品管理",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PURCHASER]
      }
    }
  ]
};
