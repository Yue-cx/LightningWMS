import request from "@/utils/request";

export function getConfigPage(params) {
  return request({
    url: "/configs",
    method: "get",
    params
  });
}

export function getConfigDetail(id) {
  return request({
    url: `/configs/${id}`,
    method: "get"
  });
}

export function createConfig(data) {
  return request({
    url: "/configs",
    method: "post",
    data
  });
}

export function updateConfig(id, data) {
  return request({
    url: `/configs/${id}`,
    method: "put",
    data
  });
}

export function updateConfigStatus(id, data) {
  return request({
    url: `/configs/${id}/status`,
    method: "put",
    data
  });
}
