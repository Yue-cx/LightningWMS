<template>
  <aside class="sidebar">
    <div class="brand">
      <div class="brand-mark">LW</div>
      <div>
        <div class="brand-title">闪电仓</div>
        <div class="brand-sub">业务管理系统</div>
      </div>
    </div>

    <el-menu
      :default-active="$route.path"
      background-color="transparent"
      text-color="#d1d5db"
      active-text-color="#ffffff"
      router
      class="sidebar-menu"
    >
      <template v-for="route in sidebarRoutes">
        <el-submenu
          v-if="hasVisibleChildren(route)"
          :key="route.path"
          :index="route.path"
        >
          <template slot="title">
            <i :class="route.meta && route.meta.icon"></i>
            <span>{{ route.meta && route.meta.title }}</span>
          </template>
          <el-menu-item
            v-for="child in route.children"
            :key="resolvePath(route.path, child.path)"
            :index="resolvePath(route.path, child.path)"
          >
            {{ child.meta && child.meta.title }}
          </el-menu-item>
        </el-submenu>

        <el-menu-item
          v-else
          :key="resolveSinglePath(route)"
          :index="resolveSinglePath(route)"
        >
          <i :class="route.meta && route.meta.icon"></i>
          <span slot="title">{{ route.meta && route.meta.title }}</span>
        </el-menu-item>
      </template>
    </el-menu>
  </aside>
</template>

<script>
import { constantRoutes } from "@/router";

export default {
  name: "AppSidebar",
  computed: {
    sidebarRoutes() {
      return constantRoutes.filter((route) => !route.hidden && route.meta);
    }
  },
  methods: {
    hasVisibleChildren(route) {
      return route.children && route.children.length > 0;
    },
    resolvePath(basePath, path) {
      return `${basePath}/${path}`.replace("//", "/");
    },
    resolveSinglePath(route) {
      const child = route.children && route.children[0];
      return child ? this.resolvePath(route.path, child.path) : route.path;
    }
  }
};
</script>

<style scoped>
.sidebar {
  width: 260px;
  padding: 24px 18px;
  background: linear-gradient(180deg, #0f172a 0%, #172554 100%);
  color: #fff;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
  padding: 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.06);
}

.brand-mark {
  display: grid;
  width: 44px;
  height: 44px;
  place-items: center;
  border-radius: 14px;
  background: linear-gradient(135deg, #14b8a6 0%, #22c55e 100%);
  font-weight: 700;
}

.brand-title {
  font-size: 16px;
  font-weight: 700;
}

.brand-sub {
  margin-top: 4px;
  font-size: 12px;
  color: #cbd5e1;
}

.sidebar-menu {
  border-right: none;
}
</style>

