import { getUserInfo, login, logout, type LoginReq, type UserInfo } from '@/api/user'

/** 鉴权适配层：登录、取用户信息与权限标识、登出。菜单来源变化时只改这一层。 */
export interface AuthAdapter {
  login(credentials: LoginReq): Promise<{ tokenValue: string }>
  fetchUserInfo(): Promise<UserInfo>
  logout(): Promise<void>
}

const amaoAuthAdapter: AuthAdapter = {
  async login(credentials) {
    const result = await login(credentials)
    if (!result.tokenValue) {
      throw new Error('登录响应缺少 tokenValue')
    }
    return { tokenValue: result.tokenValue }
  },
  fetchUserInfo: () => getUserInfo(),
  logout: () => logout(),
}

let adapter: AuthAdapter = amaoAuthAdapter

export function setAuthAdapter(next: AuthAdapter): void {
  adapter = next
}

export function getAuthAdapter(): AuthAdapter {
  return adapter
}
