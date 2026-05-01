import axios from "axios";
import { getToken, removeToken } from "./auth";
import {
  markErrorAsHandled,
  resolveErrorMessage,
  showBusinessErrorMessage
} from "./app-error";

const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API,
  timeout: 10000
});

let handlingUnauthorized = false;

function redirectToLogin(message) {
  if (handlingUnauthorized) {
    return;
  }
  handlingUnauthorized = true;
  showBusinessErrorMessage(message || "登录已失效，请重新登录");
  removeToken();
  const currentHash = window.location.hash ? window.location.hash.replace(/^#/, "") : "";
  const redirect = currentHash && !currentHash.startsWith("/login") ? currentHash : "";
  const target = redirect ? `#/login?redirect=${encodeURIComponent(redirect)}` : "#/login";
  window.location.replace(target);
  window.setTimeout(() => {
    handlingUnauthorized = false;
  }, 200);
}

service.interceptors.request.use(
  (config) => {
    const token = getToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

service.interceptors.response.use(
  async (response) => {
    if (response.config && response.config.responseType === "blob") {
      const contentType = response.headers["content-type"] || "";
      if (contentType.includes("application/json")) {
        const text = await response.data.text();
        const res = text ? JSON.parse(text) : {};
        if (res.code === 401) {
          redirectToLogin(res.message);
          return Promise.reject(markErrorAsHandled(new Error(res.message || "未登录或登录已失效"), res.message || "未登录或登录已失效"));
        }
        if (res.code === 403) {
          const message = res.message || "无权限访问";
          showBusinessErrorMessage(message);
          return Promise.reject(markErrorAsHandled(new Error(message), message));
        }
        {
          const message = res.message || "请求失败";
          showBusinessErrorMessage(message);
          return Promise.reject(markErrorAsHandled(new Error(message), message));
        }
      }
      return response.data;
    }
    const res = response.data;
    if (res.code && res.code !== 200) {
      if (res.code === 401) {
        redirectToLogin(res.message);
        return Promise.reject(markErrorAsHandled(new Error(res.message || "未登录或登录已失效"), res.message || "未登录或登录已失效"));
      }
      if (res.code === 403) {
        const message = res.message || "无权限访问";
        showBusinessErrorMessage(message);
        return Promise.reject(markErrorAsHandled(new Error(message), message));
      }
      {
        const message = res.message || "请求失败";
        showBusinessErrorMessage(message);
        return Promise.reject(markErrorAsHandled(new Error(message), message));
      }
    }
    return res;
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      redirectToLogin(error.message);
      return Promise.reject(markErrorAsHandled(error, "登录已失效，请重新登录"));
    }
    if (error.response && error.response.status === 403) {
      showBusinessErrorMessage("无权限访问");
      return Promise.reject(markErrorAsHandled(error, "无权限访问"));
    }
    {
      const message = resolveErrorMessage(error, "网络异常");
      showBusinessErrorMessage(message);
      return Promise.reject(markErrorAsHandled(error, message));
    }
  }
);

export default service;
