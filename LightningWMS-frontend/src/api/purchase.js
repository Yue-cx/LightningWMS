import request from "@/utils/request";

export function getPurchaseOrderPage(params) {
  return request({
    url: "/purchase-orders",
    method: "get",
    params
  });
}

export function exportPurchaseOrders(params) {
  return request({
    url: "/purchase-orders/export",
    method: "get",
    params,
    responseType: "blob"
  });
}

export function getPurchaseOrderDetail(id) {
  return request({
    url: `/purchase-orders/${id}`,
    method: "get"
  });
}

export function createPurchaseOrder(data) {
  return request({
    url: "/purchase-orders",
    method: "post",
    data
  });
}

export function updatePurchaseOrder(id, data) {
  return request({
    url: `/purchase-orders/${id}`,
    method: "put",
    data
  });
}

export function updatePurchaseOrderStatus(id, data) {
  return request({
    url: `/purchase-orders/${id}/status`,
    method: "put",
    data
  });
}

export function confirmPurchaseInbound(id, data) {
  return request({
    url: `/purchase-orders/${id}/confirm-inbound`,
    method: "post",
    data
  });
}

export function getPurchaseInboundRecords(id) {
  return request({
    url: `/purchase-orders/${id}/inbounds`,
    method: "get"
  });
}

export function getWarehouseOptions() {
  return request({
    url: "/warehouses/options",
    method: "get"
  });
}
