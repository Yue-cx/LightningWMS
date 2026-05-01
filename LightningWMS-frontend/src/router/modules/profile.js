import Layout from "@/layout";
import { ROLE_CODES } from "@/utils/role";

export default {
  path: "/profile",
  component: Layout,
  redirect: "/profile/index",
  meta: {
    title: "个人中心",
    icon: "el-icon-user",
    roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PURCHASER, ROLE_CODES.PICKER]
  },
  children: [
    {
      path: "index",
      name: "ProfileCenter",
      component: () => import("@/views/profile/index.vue"),
      meta: {
        title: "个人中心",
        roles: [ROLE_CODES.ADMIN, ROLE_CODES.MANAGER, ROLE_CODES.PURCHASER, ROLE_CODES.PICKER]
      }
    }
  ]
};
