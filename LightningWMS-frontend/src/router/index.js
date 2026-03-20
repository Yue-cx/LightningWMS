import Vue from "vue";
import Router from "vue-router";

import Layout from "@/layout";
import systemRoutes from "./modules/system";
import productRoutes from "./modules/product";
import inventoryRoutes from "./modules/inventory";
import purchaseRoutes from "./modules/purchase";
import orderRoutes from "./modules/order";
import outboundRoutes from "./modules/outbound";
import analysisRoutes from "./modules/analysis";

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
      icon: "el-icon-data-analysis"
    },
    children: [
      {
        path: "dashboard",
        name: "Dashboard",
        component: () => import("@/views/dashboard/index.vue"),
        meta: {
          title: "工作台"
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
  analysisRoutes
];

const createRouter = () =>
  new Router({
    mode: "hash",
    scrollBehavior: () => ({ y: 0 }),
    routes: constantRoutes
  });

const router = createRouter();

export default router;
