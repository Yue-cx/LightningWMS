import request from "@/utils/request";

export function getWavePage(params) {
  return request({
    url: "/waves",
    method: "get",
    params
  });
}

export function exportWaves(params) {
  return request({
    url: "/waves/export",
    method: "get",
    params,
    responseType: "blob"
  });
}

export function getWaveDetail(id) {
  return request({
    url: `/waves/${id}`,
    method: "get"
  });
}

export function createWave(data) {
  return request({
    url: "/waves",
    method: "post",
    data
  });
}

export function updateWave(id, data) {
  return request({
    url: `/waves/${id}`,
    method: "put",
    data
  });
}

export function updateWaveStatus(id, data) {
  return request({
    url: `/waves/${id}/status`,
    method: "put",
    data
  });
}

export function getWaveWarehouseOptions() {
  return request({
    url: "/warehouses/options",
    method: "get"
  });
}

export function getWaveOptions() {
  return request({
    url: "/waves/options",
    method: "get"
  });
}
