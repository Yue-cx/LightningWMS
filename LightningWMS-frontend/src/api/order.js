import request from "@/utils/request";

export function getOrderPage(params) {
  return request({
    url: "/orders",
    method: "get",
    params
  });
}

export function exportOrders(params) {
  return request({
    url: "/orders/export",
    method: "get",
    params,
    responseType: "blob"
  });
}

export function getOrderDetail(id) {
  return request({
    url: `/orders/${id}`,
    method: "get"
  });
}

export function createOrder(data) {
  return request({
    url: "/orders",
    method: "post",
    data
  });
}

export function updateOrder(id, data) {
  return request({
    url: `/orders/${id}`,
    method: "put",
    data
  });
}

export function updateOrderStatus(id, data) {
  return request({
    url: `/orders/${id}/status`,
    method: "put",
    data
  });
}

export function getOrderWarehouseOptions() {
  return request({
    url: "/warehouses/options",
    method: "get"
  });
}
