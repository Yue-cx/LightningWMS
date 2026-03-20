import router from "./router";
import store from "./store";
import { getToken } from "./utils/auth";

const whiteList = ["/login"];

router.beforeEach((to, from, next) => {
  const hasToken = getToken();

  if (hasToken) {
    if (to.path === "/login") {
      next({ path: "/" });
      return;
    }

    if (!store.state.user.token) {
      store.commit("user/SET_TOKEN", hasToken);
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

