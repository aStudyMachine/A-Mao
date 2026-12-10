import type { Router } from 'vue-router'

import { removeDynamicRoutes } from '@/router/dynamic'
import { usePermissionStore } from '@/stores/permission'
import { useTabsStore } from '@/stores/tabs'
import { useUserStore } from '@/stores/user'

/** 清空登录态与动态路由，鉴权失效与主动登出共用。 */
export function clearSession(router: Router): void {
  useUserStore().reset()
  usePermissionStore().reset()
  useTabsStore().reset()
  removeDynamicRoutes(router)
}
