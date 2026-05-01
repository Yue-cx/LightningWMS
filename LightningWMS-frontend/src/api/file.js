import request from "@/utils/request";

export function uploadAvatar(file) {
  const formData = new FormData();
  formData.append("file", file);
  return request({
    url: "/files/avatars",
    method: "post",
    data: formData
  });
}

export function uploadProductImage(file) {
  const formData = new FormData();
  formData.append("file", file);
  return request({
    url: "/files/product-images",
    method: "post",
    data: formData
  });
}
