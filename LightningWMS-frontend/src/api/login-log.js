import request from "@/utils/request";

export function getLoginLogs(params) {
  return request({
    url: "/logs/login",
    method: "get",
    params
  });
}

export function getLoginLogDetail(id) {
  return request({
    url: `/logs/login/${id}`,
    method: "get"
  });
}

export function exportLoginLogs(params) {
  return request({
    url: "/logs/login/export",
    method: "get",
    params,
    responseType: "blob"
  });
}
