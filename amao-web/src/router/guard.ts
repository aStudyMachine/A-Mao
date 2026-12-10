import type { Router } from 'vue-router'

import { usePermissionStore } from '@/stores/permission'
import { useUserStore } from '@/stores/user'
import { clearSession } from '@/utils/session'

import { addDynamicRoutes } from './dynamic'
import { asyncRoutes, buildMenus, filterAsyncRoutes } from './routes'

/** 登录校验与动态路由注入：首次通过校验时拉用户信息、过滤路由并重建导航。 */
export function setupRouterGuard(router: Router): void {
  router.beforeEach(async (to) => {
    const userStore = useUserStore()

    if (to.meta.public) {
      if (to.name === 'Login' && userStore.isLogged) {
        return { path: '/' }
      }
      return true
    }

    if (!userStore.isLogged) {
      return { name: 'Login', query: { redirect: to.fullPath } }
    }

    const permissionStore = usePermissionStore()
    if (permissionStore.generated) {
      return true
    }

    try {
      await userStore.loadUserInfo()
    } catch {
      clearSession(router)
      return { name: 'Login', query: { redirect: to.fullPath } }
    }

    const accessible = filterAsyncRoutes(asyncRoutes, userStore.permissions)
    addDynamicRoutes(router, accessible)
    permissionStore.setMenus(buildMenus(accessible))
    // 不能展开 to：那时命中的是兜底路由，name 会带着兜底记录，按名解析回不到新注入的路由
    return { path: to.path, query: to.query, hash: to.hash, replace: true }
  })
}
