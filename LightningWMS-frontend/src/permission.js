import router from "./router";
import store from "./store";
import { constantRoutes } from "./router";
import { getToken } from "./utils/auth";
import { getFirstAccessibleMenuPath, getFirstAccessiblePath, hasMenuPathPermission, hasRoutePermission } from "./utils/role";

const whiteList = ["/login"];

router.beforeEach(async (to, from, next) => {
  const hasToken = getToken();

  if (hasToken) {
    if (to.path === "/login") {
      next({ path: "/" });
      return;
    }

    if (!store.state.user.token) {
      store.commit("user/SET_TOKEN", hasToken);
    }

    if (!store.state.user.userInfo.id) {
      try {
        await store.dispatch("user/fetchCurrentUser");
      } catch (error) {
        await store.dispatch("user/logout");
        next("/login");
        return;
      }
    }

    const menus = store.state.user.userInfo.menus;
    if (!hasMenuPathPermission(to.path, menus)) {
      next(getFirstAccessibleMenuPath(menus));
      return;
    }

    const roles = store.state.user.userInfo.roles || [];
    const matchedRoutes = to.matched.filter((routeRecord) => routeRecord.meta && routeRecord.meta.roles);
    const hasAccess = matchedRoutes.every((routeRecord) => hasRoutePermission(routeRecord, roles));
    if (!hasAccess) {
      next(getFirstAccessiblePath(constantRoutes, roles));
      return;
    }

    next();
    return;
  }

  if (whiteList.includes(to.path)) {
    next();
    return;
  }

  next("/login");
});
