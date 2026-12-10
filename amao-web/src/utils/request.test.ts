import type { AxiosAdapter, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, describe, expect, it, vi } from 'vitest'

import { useUserStore } from '@/stores/user'

import { ApiError } from './error'
import { httpClient, request, setUnauthorizedHandler } from './request'

function stubAdapter(
  status: number,
  body: unknown,
  headers: Record<string, string> = {},
): AxiosAdapter {
  return async (config) =>
    ({ data: body, status, statusText: 'OK', headers, config }) as AxiosResponse
}

describe('请求层', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    setUnauthorizedHandler(() => undefined)
  })

  it('code 为 0 时返回 data', async () => {
    httpClient.defaults.adapter = stubAdapter(200, { code: 0, data: { id: 1 }, message: 'ok' })
    await expect(request.post<{ id: number }>('/x')).resolves.toEqual({ id: 1 })
  })

  it('请求头带 Authorization 与 traceId', async () => {
    useUserStore().token = 'abc'
    let captured: InternalAxiosRequestConfig | undefined
    httpClient.defaults.adapter = async (config) => {
      captured = config as InternalAxiosRequestConfig
      return {
        data: { code: 0, data: null, message: 'ok' },
        status: 200,
        statusText: 'OK',
        headers: {},
        config,
      } as AxiosResponse
    }

    await request.post('/x')

    expect(captured?.headers.get('Authorization')).toBe('Bearer abc')
    expect(String(captured?.headers.get('traceId'))).toMatch(/^[0-9a-f]{32}$/)
  })

  it('code 401 抛 ApiError，并发时只触发一次登出', async () => {
    const handler = vi.fn(() => new Promise<void>((resolve) => setTimeout(resolve, 10)))
    setUnauthorizedHandler(handler)
    httpClient.defaults.adapter = stubAdapter(
      200,
      { code: 401, data: null, message: '请求未授权' },
      { traceid: 'trace-1' },
    )

    const results = await Promise.allSettled([request.post('/a'), request.post('/b')])
    await new Promise((resolve) => setTimeout(resolve, 30))

    const rejected = results[0] as PromiseRejectedResult
    expect(rejected.reason).toBeInstanceOf(ApiError)
    expect((rejected.reason as ApiError).code).toBe(401)
    expect((rejected.reason as ApiError).traceId).toBe('trace-1')
    expect(handler).toHaveBeenCalledTimes(1)
  })

  it('code 403 抛 ApiError 但不触发登出', async () => {
    const handler = vi.fn()
    setUnauthorizedHandler(handler)
    httpClient.defaults.adapter = stubAdapter(200, {
      code: 403,
      data: null,
      message: '无访问权限',
    })

    await expect(request.post('/x')).rejects.toBeInstanceOf(ApiError)
    expect(handler).not.toHaveBeenCalled()
  })

  it('HTTP 500 抛 ApiError 并保留 traceId', async () => {
    httpClient.defaults.adapter = stubAdapter(
      500,
      { code: 500, data: null, message: '服务器内部错误' },
      { traceid: 'trace-500' },
    )

    const error = await request.post('/x').catch((err: unknown) => err)

    expect(error).toBeInstanceOf(ApiError)
    expect((error as ApiError).code).toBe(500)
    expect((error as ApiError).traceId).toBe('trace-500')
  })
})
