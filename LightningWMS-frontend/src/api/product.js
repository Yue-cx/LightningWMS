import request from "@/utils/request";

export function getCategoryPage(params) {
  return request({
    url: "/categories",
    method: "get",
    params
  });
}

export function exportCategories(params) {
  return request({
    url: "/categories/export",
    method: "get",
    params,
    responseType: "blob"
  });
}

export function getCategoryDetail(id) {
  return request({
    url: `/categories/${id}`,
    method: "get"
  });
}

export function createCategory(data) {
  return request({
    url: "/categories",
    method: "post",
    data
  });
}

export function updateCategory(id, data) {
  return request({
    url: `/categories/${id}`,
    method: "put",
    data
  });
}

export function updateCategoryStatus(id, data) {
  return request({
    url: `/categories/${id}/status`,
    method: "put",
    data
  });
}

export function getProductPage(params) {
  return request({
    url: "/products",
    method: "get",
    params
  });
}

export function exportProducts(params) {
  return request({
    url: "/products/export",
    method: "get",
    params,
    responseType: "blob"
  });
}

export function getProductDetail(id) {
  return request({
    url: `/products/${id}`,
    method: "get"
  });
}

export function createProduct(data) {
  return request({
    url: "/products",
    method: "post",
    data
  });
}

export function updateProduct(id, data) {
  return request({
    url: `/products/${id}`,
    method: "put",
    data
  });
}

export function updateProductStatus(id, data) {
  return request({
    url: `/products/${id}/status`,
    method: "put",
    data
  });
}

export function getCategoryOptions() {
  return request({
    url: "/categories/options",
    method: "get"
  });
}

export function getProductOptions() {
  return request({
    url: "/products/options",
    method: "get"
  });
}
