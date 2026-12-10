import { defineStore } from 'pinia'

import type { LoginReq, UserInfo } from '@/api/user'
import { getAuthAdapter } from '@/utils/auth'

export const useUserStore = defineStore(
  'user',
  () => {
    const token = ref('')
    const userInfo = ref<UserInfo | null>(null)
    const roles = ref<string[]>([])
    const permissions = ref<string[]>([])

    const isLogged = computed(() => token.value !== '')

    async function login(credentials: LoginReq): Promise<void> {
      const result = await getAuthAdapter().login(credentials)
      token.value = result.tokenValue
    }

    async function loadUserInfo(): Promise<void> {
      const info = await getAuthAdapter().fetchUserInfo()
      userInfo.value = info
      roles.value = info.roles ?? []
      permissions.value = info.permissions ?? []
    }

    async function logout(): Promise<void> {
      try {
        await getAuthAdapter().logout()
      } finally {
        reset()
      }
    }

    function reset(): void {
      token.value = ''
      userInfo.value = null
      roles.value = []
      permissions.value = []
    }

    return { token, userInfo, roles, permissions, isLogged, login, loadUserInfo, logout, reset }
  },
  { persist: { pick: ['token'] } },
)
