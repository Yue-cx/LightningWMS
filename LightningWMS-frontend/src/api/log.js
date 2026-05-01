import request from "@/utils/request";

export function getOperateLogs(params) {
  return request({
    url: "/logs/operate",
    method: "get",
    params
  });
}

export function getOperateLogDetail(id) {
  return request({
    url: `/logs/operate/${id}`,
    method: "get"
  });
}

export function exportOperateLogs(params) {
  return request({
    url: "/logs/operate/export",
    method: "get",
    params,
    responseType: "blob"
  });
}
