import Vue from "vue";
import Router from "vue-router";

import Layout from "@/layout";
import { ROLE_CODES } from "@/utils/role";
import systemRoutes from "./modules/system";
import productRoutes from "./modules/product";
import inventoryRoutes from "./modules/inventory";
import purchaseRoutes from "./modules/purchase";
import orderRoutes from "./modules/order";
import outboundRoutes from "./modules/outbound";
import analysisRoutes from "./modules/analysis";
import profileRoutes from "./modules/profile";

Vue.use(Router);

export const constantRoutes = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/login/index.vue"),
    hidden: true
  },
  {
    path: "/",
    component: Layout,
    redirect: "/dashboard",
    meta: {
      title: "工作台",
      icon: "el-icon-data-analysis",
      roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PURCHASER, ROLE_CODES.PICKER]
    },
    children: [
      {
        path: "dashboard",
        name: "Dashboard",
        component: () => import("@/views/dashboard/index.vue"),
        meta: {
          title: "工作台",
          roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PURCHASER, ROLE_CODES.PICKER]
        }
      }
    ]
  },
  systemRoutes,
  productRoutes,
  inventoryRoutes,
  purchaseRoutes,
  orderRoutes,
  outboundRoutes,
  analysisRoutes,
  profileRoutes
];

const createRouter = () =>
  new Router({
    mode: "hash",
    scrollBehavior: () => ({ y: 0 }),
    routes: constantRoutes
  });

const router = createRouter();

export default router;
