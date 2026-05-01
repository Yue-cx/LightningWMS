import request from "@/utils/request";

export function getLocationPage(params) {
  return request({
    url: "/locations",
    method: "get",
    params
  });
}

export function getLocationMap(params) {
  return request({
    url: "/locations/map",
    method: "get",
    params
  });
}

export function getAreaOptions(params) {
  return request({
    url: "/areas/options",
    method: "get",
    params
  });
}

export function createArea(data) {
  return request({
    url: "/areas",
    method: "post",
    data
  });
}

export function getLocationDetail(id) {
  return request({
    url: `/locations/${id}`,
    method: "get"
  });
}

export function createLocation(data) {
  return request({
    url: "/locations",
    method: "post",
    data
  });
}

export function updateLocation(id, data) {
  return request({
    url: `/locations/${id}`,
    method: "put",
    data
  });
}

export function updateLocationStatus(id, data) {
  return request({
    url: `/locations/${id}/status`,
    method: "put",
    data
  });
}

export function getInventoryPage(params) {
  return request({
    url: "/inventories",
    method: "get",
    params
  });
}

export function exportInventories(params) {
  return request({
    url: "/inventories/export",
    method: "get",
    params,
    responseType: "blob"
  });
}

export function getProductStockLocations(productId) {
  return request({
    url: `/inventories/product/${productId}`,
    method: "get"
  });
}

export function getInventoryRecordPage(params) {
  return request({
    url: "/inventories/records",
    method: "get",
    params
  });
}

export function getInventoryAlertSummary() {
  return request({
    url: "/inventories/alerts/summary",
    method: "get"
  });
}

export function getInventoryAlertProducts(params) {
  return request({
    url: "/inventories/alerts/products",
    method: "get",
    params
  });
}

export function getLocationOptions(params) {
  return request({
    url: "/locations/options",
    method: "get",
    params
  });
}

export function updateInventorySafetyStock(productId, data) {
  return request({
    url: `/inventories/product/${productId}/safety-stock`,
    method: "put",
    data
  });
}
