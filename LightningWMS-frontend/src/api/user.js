import request from "@/utils/request";

export function getUserPage(params) {
  return request({
    url: "/users",
    method: "get",
    params
  });
}

export function exportUsers(params) {
  return request({
    url: "/users/export",
    method: "get",
    params,
    responseType: "blob"
  });
}

export function getUserDetail(id) {
  return request({
    url: `/users/${id}`,
    method: "get"
  });
}

export function createUser(data) {
  return request({
    url: "/users",
    method: "post",
    data
  });
}

export function updateUser(id, data) {
  return request({
    url: `/users/${id}`,
    method: "put",
    data
  });
}

export function updateUserRoles(id, data) {
  return request({
    url: `/users/${id}/roles`,
    method: "put",
    data
  });
}

export function updateUserStatus(id, data) {
  return request({
    url: `/users/${id}/status`,
    method: "put",
    data
  });
}

export function getRoleOptions() {
  return request({
    url: "/roles/options",
    method: "get"
  });
}
