import request from "@/utils/request";

export function getPickTaskPage(params) {
  return request({
    url: "/picks/tasks",
    method: "get",
    params
  });
}

export function exportPickTasks(params) {
  return request({
    url: "/picks/tasks/export",
    method: "get",
    params,
    responseType: "blob"
  });
}

export function getPickTaskDetail(id) {
  return request({
    url: `/picks/tasks/${id}`,
    method: "get"
  });
}

export function receivePickTask(id) {
  return request({
    url: `/picks/tasks/${id}/receive`,
    method: "put"
  });
}

export function startPickTask(id) {
  return request({
    url: `/picks/tasks/${id}/start`,
    method: "put"
  });
}

export function finishPickTask(id) {
  return request({
    url: `/picks/tasks/${id}/finish`,
    method: "put"
  });
}

export function getOutboundPage(params) {
  return request({
    url: "/outbounds",
    method: "get",
    params
  });
}

export function exportOutbounds(params) {
  return request({
    url: "/outbounds/export",
    method: "get",
    params,
    responseType: "blob"
  });
}

export function getOutboundDetail(id) {
  return request({
    url: `/outbounds/${id}`,
    method: "get"
  });
}

export function getOutboundTrace(id) {
  return request({
    url: `/outbounds/${id}/trace`,
    method: "get"
  });
}

export function createOutbound(data) {
  return request({
    url: "/outbounds",
    method: "post",
    data
  });
}

export function reviewOutbound(id, data) {
  return request({
    url: `/outbounds/${id}/review`,
    method: "put",
    data
  });
}

export function confirmOutbound(id) {
  return request({
    url: `/outbounds/${id}/confirm`,
    method: "put"
  });
}
