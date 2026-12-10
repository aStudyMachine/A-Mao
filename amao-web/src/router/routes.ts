import type { RouteRecordRaw } from 'vue-router'

/** 菜单节点，由可访问路由树派生，供侧边栏渲染。 */
export interface MenuNode {
  path: string
  title: string
  icon?: string
  children?: MenuNode[]
}

/** 无需登录即可访问的路由。 */
export const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', public: true },
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/error/403.vue'),
    meta: { title: '无访问权限', public: true },
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在', public: true },
  },
  {
    path: '/500',
    name: 'ServerError',
    component: () => import('@/views/error/500.vue'),
    meta: { title: '服务异常', public: true },
  },
  {
    path: '/',
    name: 'Root',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [],
  },
  {
    // 不跳转：未注册的业务路由要先交给守卫注入动态路由，注入后仍无匹配才落到这里
    path: '/:pathMatch(.*)*',
    name: 'NotFoundCatchAll',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在' },
  },
]

/** 登录后按权限标识注入的业务路由；meta.permissions 缺省表示登录即可访问。 */
export const asyncRoutes: RouteRecordRaw[] = [
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/dashboard/index.vue'),
    meta: { title: '首页', icon: 'ep:home-filled' },
  },
  {
    path: '/system',
    name: 'System',
    redirect: '/system/dict',
    meta: { title: '系统管理', icon: 'ep:setting' },
    children: [
      {
        path: 'dict',
        name: 'SystemDict',
        component: () => import('@/views/system/dict/index.vue'),
        meta: { title: '字典管理', icon: 'ep:collection', permissions: ['sys:dict:list'] },
      },
    ],
  },
]

/** 过滤出当前权限标识可访问的路由；子路由全被过滤时父路由一并剔除。 */
export function filterAsyncRoutes(
  routes: RouteRecordRaw[],
  permissions: string[],
): RouteRecordRaw[] {
  return routes.reduce<RouteRecordRaw[]>((accessible, route) => {
    const required = route.meta?.permissions
    if (required?.length && !required.some((item) => permissions.includes(item))) {
      return accessible
    }
    if (!route.children?.length) {
      accessible.push(route)
      return accessible
    }
    const children = filterAsyncRoutes(route.children, permissions)
    if (children.length) {
      accessible.push({ ...route, children } as RouteRecordRaw)
    }
    return accessible
  }, [])
}

function resolvePath(parentPath: string, path: string): string {
  if (path.startsWith('/')) {
    return path
  }
  return `${parentPath.replace(/\/$/, '')}/${path}`
}

/** 把路由树转成菜单树，路径拼成绝对路径。 */
export function buildMenus(routes: RouteRecordRaw[], parentPath = ''): MenuNode[] {
  return routes.map((route) => {
    const path = resolvePath(parentPath, route.path)
    return {
      path,
      title: route.meta?.title ?? path,
      icon: route.meta?.icon,
      children: route.children?.length ? buildMenus(route.children, path) : undefined,
    }
  })
}
