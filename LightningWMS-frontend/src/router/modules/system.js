import Layout from "@/layout";

export default {
  path: "/system",
  component: Layout,
  redirect: "/system/user",
  meta: {
    title: "系统管理",
    icon: "el-icon-setting"
  },
  children: [
    {
      path: "user",
      name: "SystemUser",
      component: () => import("@/views/system/user/index.vue"),
      meta: {
        title: "用户管理"
      }
    }
  ]
};

