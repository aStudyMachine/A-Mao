import { createPinia, setActivePinia } from 'pinia'
import { createMemoryHistory, createRouter, type Router, type RouteRecordRaw } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

import { usePermissionStore } from '@/stores/permission'
import { useUserStore } from '@/stores/user'
import { setAuthAdapter } from '@/utils/auth'

import { setupRouterGuard } from './guard'
import { constantRoutes } from './routes'

// 视图组件换成空组件：守卫测试只关心路由匹配与权限，避免加载组件库样式
vi.mock('./routes', async (importOriginal) => {
  const actual = await importOriginal<typeof import('./routes')>()
  const stub = (routes: readonly RouteRecordRaw[]): RouteRecordRaw[] =>
    routes.map(
      (route) =>
        ({
          ...route,
          component: { render: () => null },
          ...(route.children ? { children: stub(route.children) } : {}),
        }) as unknown as RouteRecordRaw,
    )
  return {
    ...actual,
    constantRoutes: stub(actual.constantRoutes),
    asyncRoutes: stub(actual.asyncRoutes),
  }
})

function createTestRouter(): Router {
  const router = createRouter({ history: createMemoryHistory(), routes: constantRoutes })
  setupRouterGuard(router)
  return router
}

function mockAuth(permissions: string[]): void {
  setAuthAdapter({
    login: vi.fn(),
    fetchUserInfo: vi.fn().mockResolvedValue({
      id: 1,
      username: 'admin',
      realName: '超级管理员',
      roles: ['admin'],
      permissions,
    }),
    logout: vi.fn(),
  })
}

describe('路由守卫', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('未登录访问业务页时跳登录并带 redirect', async () => {
    const router = createTestRouter()

    await router.push('/dashboard')

    expect(router.currentRoute.value.name).toBe('Login')
    expect(router.currentRoute.value.query.redirect).toBe('/dashboard')
  })

  it('登录后拉取用户信息并注入有权限的路由', async () => {
    mockAuth(['sys:dict:list'])
    useUserStore().token = 'utk'
    const router = createTestRouter()

    await router.push('/system/dict')

    expect(router.currentRoute.value.name).toBe('SystemDict')
    expect(router.currentRoute.value.path).toBe('/system/dict')
    expect(usePermissionStore().menus.map((menu) => menu.path)).toEqual(['/dashboard', '/system'])
  })

  it('缺少权限标识时业务页不可达', async () => {
    mockAuth([])
    useUserStore().token = 'utk'
    const router = createTestRouter()

    await router.push('/system/dict')

    expect(router.currentRoute.value.name).toBe('NotFoundCatchAll')
    expect(usePermissionStore().menus.map((menu) => menu.path)).toEqual(['/dashboard'])
  })

  it('已登录访问登录页时回到首页', async () => {
    mockAuth(['sys:dict:list'])
    useUserStore().token = 'utk'
    const router = createTestRouter()

    await router.push('/login')

    expect(router.currentRoute.value.name).toBe('Dashboard')
  })
})
