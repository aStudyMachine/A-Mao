import type { AxiosRequestConfig } from 'axios'

import type { components } from './generated/system'

import { request } from '@/utils/request'

export type ListDictValuesReq = components['schemas']['ListDictValuesReqDTO']
export type DictValue = components['schemas']['DictValueResponse']

export function listDictValues(
  data: ListDictValuesReq,
  config?: AxiosRequestConfig,
): Promise<DictValue[]> {
  return request.post<DictValue[]>('/system/dict/listDictValues', data, config)
}
