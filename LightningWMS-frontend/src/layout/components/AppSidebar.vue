<template>
  <aside ref="sidebarShell" class="sidebar" @scroll.passive="handleSidebarScroll">
    <div class="brand">
      <img class="brand-mark" src="@/assets/images/lightningWMS.png" alt="闪电仓业务管理系统" />
      <div>
        <div class="brand-title">闪电仓</div>
        <div class="brand-sub">业务管理系统</div>
      </div>
    </div>

    <el-menu
      ref="sidebarMenu"
      :default-active="$route.path"
      :default-openeds="openedMenus"
      background-color="transparent"
      text-color="#d1d5db"
      active-text-color="#ffffff"
      router
      class="sidebar-menu"
      @open="handleMenuOpen"
      @close="handleMenuClose"
    >
      <template v-for="route in sidebarRoutes">
        <el-submenu
          v-if="hasVisibleChildren(route)"
          :key="route.path"
          :index="route.path"
        >
          <template slot="title">
            <i :class="resolveIcon(route)"></i>
            <span>{{ resolveTitle(route) }}</span>
          </template>
          <el-menu-item
            v-for="child in route.children"
            :key="resolvePath(route.path, child.path)"
            :index="resolvePath(route.path, child.path)"
          >
            {{ resolveTitle(child) }}
          </el-menu-item>
        </el-submenu>

        <el-menu-item
          v-else
          :key="resolveSinglePath(route)"
          :index="resolveSinglePath(route)"
        >
          <i :class="resolveIcon(route)"></i>
          <span slot="title">{{ resolveTitle(route) }}</span>
        </el-menu-item>
      </template>
    </el-menu>
  </aside>
</template>

<script>
import store from "@/store";
import { constantRoutes } from "@/router";
import { filterRoutesByRoles, isFrontendHiddenMenuPath } from "@/utils/role";

const SIDEBAR_OPENED_STORAGE_KEY = "lightningwms.sidebar.openedMenus";
const SIDEBAR_SCROLL_STORAGE_KEY = "lightningwms.sidebar.scrollTop";

export default {
  name: "AppSidebar",
  data() {
    return {
      openedMenus: []
    };
  },
  computed: {
    sidebarRoutes() {
      const menuTree = store.state.user.userInfo.menus || [];
      if (Array.isArray(store.state.user.userInfo.menus)) {
        return this.filterRenderableMenus(menuTree);
      }
      const roles = store.state.user.userInfo.roles || [];
      return filterRoutesByRoles(
        constantRoutes.filter((route) => !route.hidden && route.meta),
        roles
      );
    }
  },
  watch: {
    sidebarRoutes: {
      immediate: true,
      handler() {
        this.restoreOpenedMenus();
      }
    },
    "$route.path"() {
      this.$nextTick(() => {
        this.ensureCurrentRouteOpened();
        this.restoreSidebarScroll();
      });
    }
  },
  methods: {
    filterRenderableMenus(routes = [], basePath = "") {
      return (routes || [])
        .filter((route) => {
          if (!route || route.menuType === "BUTTON") {
            return false;
          }
          const fullPath = this.resolvePath(basePath, route.path || "");
          return !isFrontendHiddenMenuPath(route.path) && !isFrontendHiddenMenuPath(fullPath);
        })
        .map((route) => ({
          ...route,
          children: this.filterRenderableMenus(route.children || [], this.resolvePath(basePath, route.path || ""))
        }));
    },
    hasVisibleChildren(route) {
      return route.children && route.children.length > 0;
    },
    resolvePath(basePath, path) {
      if (!path) {
        return basePath || "/";
      }
      if (path.startsWith("/")) {
        return path;
      }
      return `${basePath}/${path}`.replace("//", "/");
    },
    resolveSinglePath(route) {
      const child = route.children && route.children[0];
      return child ? this.resolvePath(route.path, child.path) : route.path;
    },
    resolveTitle(route) {
      return (route.meta && route.meta.title) || route.menuName || "";
    },
    resolveIcon(route) {
      return (route.meta && route.meta.icon) || route.icon || "";
    },
    handleMenuOpen(index) {
      if (!index || this.openedMenus.includes(index)) {
        return;
      }
      this.openedMenus = [...this.openedMenus, index];
      this.persistOpenedMenus();
    },
    handleMenuClose(index) {
      if (!index) {
        return;
      }
      this.openedMenus = this.openedMenus.filter((item) => item !== index);
      this.persistOpenedMenus();
    },
    restoreOpenedMenus() {
      const cachedMenus = this.readOpenedMenusFromStorage();
      const validMenus = cachedMenus.filter((path) => this.hasSubmenuPath(path, this.sidebarRoutes));
      this.openedMenus = Array.from(new Set(validMenus));
      this.$nextTick(() => {
        this.syncOpenedMenus();
        this.ensureCurrentRouteOpened();
        this.restoreSidebarScroll();
      });
    },
    ensureCurrentRouteOpened() {
      const parentPaths = this.findParentPathsByRoute(this.sidebarRoutes, this.$route.path);
      if (!parentPaths.length) {
        return;
      }
      const mergedMenus = Array.from(new Set([...this.openedMenus, ...parentPaths]));
      this.openedMenus = mergedMenus;
      this.$nextTick(() => {
        parentPaths.forEach((path) => this.openMenu(path));
      });
      this.persistOpenedMenus();
    },
    syncOpenedMenus() {
      this.openedMenus.forEach((path) => this.openMenu(path));
    },
    openMenu(path) {
      if (this.$refs.sidebarMenu && path) {
        this.$refs.sidebarMenu.open(path);
      }
    },
    hasSubmenuPath(path, routes = []) {
      return (routes || []).some((route) => {
        if (this.hasVisibleChildren(route) && route.path === path) {
          return true;
        }
        return this.hasSubmenuPath(path, route.children || []);
      });
    },
    findParentPathsByRoute(routes = [], targetPath, parentPaths = []) {
      for (const route of routes) {
        const nextParents = this.hasVisibleChildren(route)
          ? [...parentPaths, route.path]
          : parentPaths;
        const routePath = this.resolveSinglePath(route);
        if (routePath === targetPath) {
          return parentPaths;
        }
        const children = route.children || [];
        for (const child of children) {
          const childPath = this.resolveSinglePath(child);
          if (childPath === targetPath) {
            return nextParents;
          }
        }
        const nestedParents = this.findParentPathsByRoute(children, targetPath, nextParents);
        if (nestedParents.length) {
          return nestedParents;
        }
      }
      return [];
    },
    readOpenedMenusFromStorage() {
      try {
        const cachedValue = window.sessionStorage.getItem(SIDEBAR_OPENED_STORAGE_KEY);
        const parsedValue = cachedValue ? JSON.parse(cachedValue) : [];
        return Array.isArray(parsedValue) ? parsedValue : [];
      } catch (error) {
        return [];
      }
    },
    persistOpenedMenus() {
      try {
        window.sessionStorage.setItem(
          SIDEBAR_OPENED_STORAGE_KEY,
          JSON.stringify(this.openedMenus)
        );
      } catch (error) {
        // Ignore storage failures and keep sidebar usable.
      }
    },
    handleSidebarScroll() {
      try {
        const scrollTop = this.$refs.sidebarShell ? this.$refs.sidebarShell.scrollTop : 0;
        window.sessionStorage.setItem(SIDEBAR_SCROLL_STORAGE_KEY, String(scrollTop));
      } catch (error) {
        // Ignore storage failures and keep sidebar usable.
      }
    },
    restoreSidebarScroll() {
      try {
        const cachedValue = window.sessionStorage.getItem(SIDEBAR_SCROLL_STORAGE_KEY);
        const scrollTop = cachedValue ? Number(cachedValue) : 0;
        if (this.$refs.sidebarShell && Number.isFinite(scrollTop)) {
          this.$refs.sidebarShell.scrollTop = scrollTop;
        }
      } catch (error) {
        // Ignore storage failures and keep sidebar usable.
      }
    }
  }
};
</script>

<style scoped>
.sidebar {
  position: sticky;
  top: 0;
  flex-shrink: 0;
  width: 260px;
  height: 100vh;
  padding: 24px 18px;
  overflow-y: auto;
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
  width: 44px;
  height: 44px;
  border-radius: 14px;
  object-fit: cover;
  background: #ffffff;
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
