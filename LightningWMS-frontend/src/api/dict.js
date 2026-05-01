import request from "@/utils/request";

export function getDictTypePage(params) {
  return request({
    url: "/dicts/types",
    method: "get",
    params
  });
}

export function getDictTypeDetail(id) {
  return request({
    url: `/dicts/types/${id}`,
    method: "get"
  });
}

export function createDictType(data) {
  return request({
    url: "/dicts/types",
    method: "post",
    data
  });
}

export function updateDictType(id, data) {
  return request({
    url: `/dicts/types/${id}`,
    method: "put",
    data
  });
}

export function updateDictTypeStatus(id, data) {
  return request({
    url: `/dicts/types/${id}/status`,
    method: "put",
    data
  });
}

export function getDictDataPage(params) {
  return request({
    url: "/dicts/data",
    method: "get",
    params
  });
}

export function getDictDataDetail(id) {
  return request({
    url: `/dicts/data/${id}`,
    method: "get"
  });
}

export function createDictData(data) {
  return request({
    url: "/dicts/data",
    method: "post",
    data
  });
}

export function updateDictData(id, data) {
  return request({
    url: `/dicts/data/${id}`,
    method: "put",
    data
  });
}

export function updateDictDataStatus(id, data) {
  return request({
    url: `/dicts/data/${id}/status`,
    method: "put",
    data
  });
}
