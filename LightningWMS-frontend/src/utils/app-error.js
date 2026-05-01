import { Message } from "element-ui";

export const APP_HANDLED_ERROR_FLAG = "__handledByApp";

let lastMessage = "";
let lastShownAt = 0;

export function markErrorAsHandled(error, message) {
  if (error && typeof error === "object") {
    error[APP_HANDLED_ERROR_FLAG] = true;
    if (message) {
      error.businessMessage = message;
    }
    return error;
  }
  const wrappedError = new Error(message || String(error || ""));
  wrappedError[APP_HANDLED_ERROR_FLAG] = true;
  if (message) {
    wrappedError.businessMessage = message;
  }
  return wrappedError;
}

export function isHandledAppError(error) {
  return Boolean(error && error[APP_HANDLED_ERROR_FLAG]);
}

export function isUserCancelError(error) {
  const value = typeof error === "string"
    ? error
    : error && (error.message || error.reason || error.businessMessage);
  return value === "cancel" || value === "close";
}

export function resolveErrorMessage(error, fallback = "系统开小差了，请稍后重试") {
  if (!error) {
    return fallback;
  }
  if (typeof error === "string") {
    return error;
  }
  if (error.businessMessage) {
    return error.businessMessage;
  }
  if (error.message) {
    return error.message;
  }
  if (error.reason && error.reason.message) {
    return error.reason.message;
  }
  return fallback;
}

export function showBusinessErrorMessage(message) {
  const nextMessage = message || "系统开小差了，请稍后重试";
  const now = Date.now();
  if (nextMessage === lastMessage && now - lastShownAt < 500) {
    return;
  }
  lastMessage = nextMessage;
  lastShownAt = now;
  Message.error(nextMessage);
}
