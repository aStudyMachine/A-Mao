import type { RouteRecordRaw, Router } from 'vue-router'

const addedRouteNames = new WeakMap<Router, string[]>()

/** 把过滤后的业务路由挂到主布局下，并记录名称以便登出时移除。 */
export function addDynamicRoutes(router: Router, routes: RouteRecordRaw[]): void {
  const names = addedRouteNames.get(router) ?? []
  routes.forEach((route) => {
    router.addRoute('Root', route)
    if (typeof route.name === 'string') {
      names.push(route.name)
    }
  })
  addedRouteNames.set(router, names)
}

export function removeDynamicRoutes(router: Router): void {
  const names = addedRouteNames.get(router)
  if (!names) {
    return
  }
  names.forEach((name) => router.removeRoute(name))
  addedRouteNames.delete(router)
}
