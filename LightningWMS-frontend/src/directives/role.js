import Vue from "vue";
import { hasAnyRole } from "@/utils/role";

function applyRolePermission(element, binding) {
  const requiredRoles = binding.value;
  if (!Array.isArray(requiredRoles) || requiredRoles.length === 0) {
    return;
  }
  if (!hasAnyRole(requiredRoles)) {
    const parent = element.parentNode;
    if (parent) {
      parent.removeChild(element);
    }
  }
}

export function registerRoleDirective() {
  Vue.directive("role", {
    inserted(element, binding) {
      applyRolePermission(element, binding);
    },
    update(element, binding) {
      applyRolePermission(element, binding);
    }
  });
}
