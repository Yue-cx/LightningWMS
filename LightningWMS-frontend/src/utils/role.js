import store from "@/store";

const HIDDEN_FRONTEND_MENU_PATHS = ["/system/role"];

export const ROLE_CODES = {
  ADMIN: "ADMIN",
  MANAGER: "MANAGER",
  PURCHASER: "PURCHASER",
  PICKER: "PICKER"
};

export function getCurrentRoles() {
  return store.state.user.userInfo.roles || [];
}

export function getCurrentPermissions() {
  return store.state.user.userInfo.permissions || [];
}

export function getCurrentMenus() {
  return store.state.user.userInfo.menus;
}

export function resolveMenuPath(basePath = "", path = "") {
  if (!path) {
    return basePath || "/";
  }
  if (path.startsWith("/")) {
    return path;
  }
  return `${basePath}/${path}`.replace("//", "/");
}

export function isFrontendHiddenMenuPath(path = "") {
  if (!path) {
    return false;
  }
  return HIDDEN_FRONTEND_MENU_PATHS.includes(path);
}

export function hasAnyRole(requiredRoles, currentRoles = getCurrentRoles()) {
  if (!requiredRoles || requiredRoles.length === 0) {
    return true;
  }
  return requiredRoles.some((role) => currentRoles.includes(role));
}

export function hasAnyPermission(requiredPermissions, currentPermissions = getCurrentPermissions()) {
  if (!requiredPermissions || requiredPermissions.length === 0) {
    return true;
  }
  return requiredPermissions.some((permission) => currentPermissions.includes(permission));
}

export function hasRoutePermission(route, roles = getCurrentRoles()) {
  return hasAnyRole(route.meta && route.meta.roles, roles);
}

export function filterRoutesByRoles(routes, roles = getCurrentRoles()) {
  return routes
    .filter((route) => hasRoutePermission(route, roles))
    .map((route) => {
      const nextRoute = {
        ...route,
        meta: route.meta ? { ...route.meta } : route.meta
      };
      if (route.children && route.children.length) {
        nextRoute.children = filterRoutesByRoles(route.children, roles);
      }
      return nextRoute;
    })
    .filter((route) => {
      if (!route.children) {
        return true;
      }
      return route.children.length > 0;
    });
}

export function getFirstAccessiblePath(routes, roles = getCurrentRoles()) {
  const accessibleRoutes = filterRoutesByRoles(routes, roles);
  for (const route of accessibleRoutes) {
    if (route.hidden) {
      continue;
    }
    if (route.children && route.children.length) {
      const child = route.children.find((item) => !item.hidden);
      if (child) {
        return `${route.path}/${child.path}`.replace("//", "/");
      }
    }
    if (route.path) {
      return route.path;
    }
  }
  return "/dashboard";
}

export function flattenMenuPaths(menus = getCurrentMenus()) {
  if (!Array.isArray(menus)) {
    return [];
  }
  const paths = [];
  const walk = (items, basePath = "") => {
    (items || []).forEach((item) => {
      if (item.menuType === "BUTTON") {
        return;
      }
      const fullPath = resolveMenuPath(basePath, item.path);
      if (!isFrontendHiddenMenuPath(item.path) && !isFrontendHiddenMenuPath(fullPath)) {
        paths.push(fullPath);
      }
      if (item.children && item.children.length) {
        walk(item.children, fullPath);
      }
    });
  };
  walk(menus);
  return Array.from(new Set(paths));
}

export function hasMenuPathPermission(path, menus = getCurrentMenus()) {
  if (!path || path === "/") {
    return true;
  }
  if (!Array.isArray(menus)) {
    return true;
  }
  const menuPaths = flattenMenuPaths(menus);
  if (!menuPaths.length) {
    return path === "/dashboard";
  }
  return menuPaths.some((item) => item === path || item.startsWith(`${path}/`) || path.startsWith(`${item}/`));
}

export function getFirstAccessibleMenuPath(menus = getCurrentMenus()) {
  const menuPaths = flattenMenuPaths(menus).filter((item) => item && item !== "/");
  return menuPaths[0] || "/dashboard";
}
