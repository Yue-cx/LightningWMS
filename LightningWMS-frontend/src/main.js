import Vue from "vue";
import ElementUI from "element-ui";
import "element-ui/lib/theme-chalk/index.css";

import App from "./App.vue";
import router from "./router";
import store from "./store";
import "./permission";
import "./assets/styles/global.css";
import lightningWmsIcon from "@/assets/images/lightningWMS.png";
import {
  isHandledAppError,
  isUserCancelError,
  markErrorAsHandled,
  resolveErrorMessage,
  showBusinessErrorMessage
} from "./utils/app-error";
import { registerPermissionDirective } from "./directives/permission";
import { registerRoleDirective } from "./directives/role";

Vue.config.productionTip = false;
Vue.use(ElementUI);
registerPermissionDirective();
registerRoleDirective();

document.title = "闪电仓业务管理系统";

const faviconLink = document.querySelector("link[rel='icon']")
  || document.createElement("link");
faviconLink.rel = "icon";
faviconLink.href = lightningWmsIcon;
document.head.appendChild(faviconLink);

Vue.config.errorHandler = (error) => {
  if (isHandledAppError(error) || isUserCancelError(error)) {
    return;
  }
  const message = resolveErrorMessage(error);
  showBusinessErrorMessage(message);
  markErrorAsHandled(error, message);
};

window.addEventListener("error", (event) => {
  const runtimeError = event.error || event;
  if (isHandledAppError(runtimeError) || isUserCancelError(runtimeError)) {
    event.preventDefault();
    return;
  }
  const message = resolveErrorMessage(runtimeError);
  showBusinessErrorMessage(message);
  markErrorAsHandled(runtimeError, message);
  event.preventDefault();
}, true);

window.addEventListener("unhandledrejection", (event) => {
  const reason = event.reason;
  if (isHandledAppError(reason) || isUserCancelError(reason)) {
    event.preventDefault();
    return;
  }
  const message = resolveErrorMessage(reason);
  showBusinessErrorMessage(message);
  markErrorAsHandled(reason, message);
  event.preventDefault();
});

new Vue({
  router,
  store,
  render: (h) => h(App)
}).$mount("#app");
