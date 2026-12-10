import type { components } from './generated/user'

import { request } from '@/utils/request'

export type LoginReq = components['schemas']['LoginReqDTO']
export type LoginResp = components['schemas']['LoginRespDTO']
export type UserInfo = components['schemas']['UserInfoDTO']

export function login(data: LoginReq): Promise<LoginResp> {
  return request.post<LoginResp>('/user/auth/login', data)
}

export function getUserInfo(): Promise<UserInfo> {
  return request.post<UserInfo>('/user/auth/getUserInfo')
}

export function logout(): Promise<void> {
  return request.post<void>('/user/auth/logout')
}
