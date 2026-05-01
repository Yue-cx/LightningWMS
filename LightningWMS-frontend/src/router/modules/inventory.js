import Layout from "@/layout";
import { ROLE_CODES } from "@/utils/role";

export default {
  path: "/inventory",
  component: Layout,
  redirect: "/inventory/warehouse",
  meta: {
    title: "库位库存",
    icon: "el-icon-box",
    roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PURCHASER]
  },
  children: [
    {
      path: "stock",
      name: "InventoryStock",
      component: () => import("@/views/inventory/stock/index.vue"),
      meta: {
        title: "库存总览",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PURCHASER]
      }
    },
    {
      path: "warehouse",
      name: "InventoryWarehouse",
      component: () => import("@/views/inventory/warehouse/index.vue"),
      meta: {
        title: "仓库管理",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER]
      }
    },
    {
      path: "location",
      name: "InventoryLocation",
      component: () => import("@/views/inventory/location/index.vue"),
      meta: {
        title: "库位管理",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PURCHASER]
      }
    }
  ]
};
