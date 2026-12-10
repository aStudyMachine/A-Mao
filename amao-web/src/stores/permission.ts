import { defineStore } from 'pinia'

import type { MenuNode } from '@/router/routes'

export const usePermissionStore = defineStore('permission', () => {
  const menus = ref<MenuNode[]>([])
  const generated = ref(false)

  function setMenus(next: MenuNode[]): void {
    menus.value = next
    generated.value = true
  }

  function reset(): void {
    menus.value = []
    generated.value = false
  }

  return { menus, generated, setMenus, reset }
})
