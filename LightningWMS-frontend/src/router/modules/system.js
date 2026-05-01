import Layout from "@/layout";
import { ROLE_CODES } from "@/utils/role";

export default {
  path: "/system",
  component: Layout,
  redirect: "/system/user",
  meta: {
    title: "系统管理",
    icon: "el-icon-setting",
    roles: [ROLE_CODES.ADMIN]
  },
  children: [
    {
      path: "user",
      name: "SystemUser",
      component: () => import("@/views/system/user/index.vue"),
      meta: {
        title: "用户管理",
        roles: [ROLE_CODES.ADMIN]
      }
    },
    {
      path: "oper-log",
      name: "SystemOperLog",
      component: () => import("@/views/system/oper-log/index.vue"),
      meta: {
        title: "操作日志",
        roles: [ROLE_CODES.ADMIN]
      }
    },
    {
      path: "login-log",
      name: "SystemLoginLog",
      component: () => import("@/views/system/login-log/index.vue"),
      meta: {
        title: "登录日志",
        roles: [ROLE_CODES.ADMIN]
      }
    }
  ]
};
