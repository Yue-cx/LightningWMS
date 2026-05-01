import Vue from "vue";
import { hasAnyPermission } from "@/utils/role";

function applyPermission(element, binding) {
  const requiredPermissions = binding.value;
  if (!Array.isArray(requiredPermissions) || requiredPermissions.length === 0) {
    return;
  }
  if (!hasAnyPermission(requiredPermissions)) {
    const parent = element.parentNode;
    if (parent) {
      parent.removeChild(element);
    }
  }
}

export function registerPermissionDirective() {
  Vue.directive("permission", {
    inserted(element, binding) {
      applyPermission(element, binding);
    },
    update(element, binding) {
      applyPermission(element, binding);
    }
  });
}
