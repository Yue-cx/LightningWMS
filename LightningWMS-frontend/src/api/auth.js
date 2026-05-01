import request from "@/utils/request";

export function login(data) {
  return request({
    url: "/auth/login",
    method: "post",
    data
  });
}

export function register(data) {
  return request({
    url: "/auth/register",
    method: "post",
    data
  });
}

export function sendRegisterCode(data) {
  return request({
    url: "/auth/register/code",
    method: "post",
    data
  });
}

export function forgotPassword(data) {
  return request({
    url: "/auth/forgot-password",
    method: "put",
    data
  });
}

export function sendForgotPasswordCode(data) {
  return request({
    url: "/auth/forgot-password/code",
    method: "post",
    data
  });
}

export function updatePassword(data) {
  return request({
    url: "/auth/password",
    method: "put",
    data
  });
}

export function getCurrentUser() {
  return request({
    url: "/auth/me",
    method: "get"
  });
}

export function getCurrentProfile() {
  return request({
    url: "/auth/profile",
    method: "get"
  });
}

export function updateCurrentProfile(data) {
  return request({
    url: "/auth/profile",
    method: "put",
    data
  });
}

export function logout() {
  return request({
    url: "/auth/logout",
    method: "post"
  });
}
