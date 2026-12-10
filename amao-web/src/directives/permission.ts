import type { App, Directive, DirectiveBinding } from 'vue'

import { useUserStore } from '@/stores/user'

type PermissionValue = string | string[]

function hideWhenForbidden(el: HTMLElement, value: PermissionValue | undefined): void {
  if (!value) {
    return
  }
  const required = Array.isArray(value) ? value : [value]
  const { permissions } = useUserStore()
  if (!required.some((item) => permissions.includes(item))) {
    el.style.display = 'none'
  }
}

/** 按钮级权限：缺少权限标识时隐藏元素。 */
export const permissionDirective: Directive<HTMLElement, PermissionValue> = {
  mounted(el: HTMLElement, binding: DirectiveBinding<PermissionValue>) {
    hideWhenForbidden(el, binding.value)
  },
}

export function setupPermissionDirective(app: App): void {
  app.directive('permission', permissionDirective)
}
