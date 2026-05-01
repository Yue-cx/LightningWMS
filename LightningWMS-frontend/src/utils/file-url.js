import defaultAvatarUrl from "@/assets/images/default-avatar.svg";

export function resolveFileUrl(url) {
  if (!url) {
    return "";
  }
  const value = String(url).trim();
  if (/^(https?:|data:|blob:)/i.test(value)) {
    return value;
  }
  const baseApi = process.env.VUE_APP_BASE_API || "";
  let origin = window.location.origin;
  try {
    origin = new URL(baseApi, window.location.origin).origin;
  } catch (error) {
    origin = window.location.origin;
  }
  return `${origin}${value.startsWith("/") ? value : `/${value}`}`;
}

export function resolveAvatarUrl(url) {
  const resolvedUrl = resolveFileUrl(url);
  return resolvedUrl || defaultAvatarUrl;
}
