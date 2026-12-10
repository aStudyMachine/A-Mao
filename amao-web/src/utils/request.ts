import axios, {
  type AxiosError,
  type AxiosInstance,
  type AxiosRequestConfig,
  type AxiosResponse,
  type AxiosResponseHeaders,
  type RawAxiosResponseHeaders,
} from 'axios'

import { useUserStore } from '@/stores/user'
import { ApiError } from './error'

/** 后端统一响应体。鉴权失败是 HTTP 200 + code 401/403，因此只能按 code 判错。 */
export interface Result<T> {
  code: number
  data: T
  message: string
}

const TOKEN_HEADER = 'Authorization'
const TRACE_ID_HEADER = 'traceId'
const SUCCESS_CODE = 0
const UNAUTHORIZED_CODE = 401

type UnauthorizedHandler = () => void

let unauthorizedHandler: UnauthorizedHandler | null = null
let unauthorizedTask: Promise<void> | null = null

/** 注册鉴权失效回调，由应用入口注入「清会话并跳登录」，使请求层不依赖路由。 */
export function setUnauthorizedHandler(handler: UnauthorizedHandler): void {
  unauthorizedHandler = handler
}

/** 并发请求同时返回 401 时只触发一次登出。 */
function triggerUnauthorized(): Promise<void> {
  unauthorizedTask ??= Promise.resolve()
    .then(() => unauthorizedHandler?.())
    .finally(() => {
      unauthorizedTask = null
    })
  return unauthorizedTask
}

function createTraceId(): string {
  return crypto.randomUUID().replaceAll('-', '').slice(0, 32)
}

function readTraceId(headers?: AxiosResponseHeaders | RawAxiosResponseHeaders): string | undefined {
  const value = headers?.['traceid']
  return typeof value === 'string' ? value : undefined
}

export const httpClient: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10_000,
})

httpClient.interceptors.request.use((config) => {
  const token = useUserStore().token
  if (token) {
    config.headers.set(TOKEN_HEADER, `Bearer ${token}`)
  }
  config.headers.set(TRACE_ID_HEADER, createTraceId())
  return config
})

httpClient.interceptors.response.use(
  (response: AxiosResponse<Result<unknown>>) => {
    const body = response.data
    const traceId = readTraceId(response.headers)
    if (body && typeof body.code === 'number') {
      if (body.code === SUCCESS_CODE) {
        return body.data as unknown as AxiosResponse
      }
      if (body.code === UNAUTHORIZED_CODE) {
        void triggerUnauthorized()
      }
      throw new ApiError(body.code, body.message, traceId)
    }
    return body as unknown as AxiosResponse
  },
  (error: AxiosError<Result<unknown>>) => {
    const body = error.response?.data
    const code = body?.code ?? error.response?.status ?? 0
    if (code === UNAUTHORIZED_CODE) {
      void triggerUnauthorized()
    }
    throw new ApiError(code, body?.message ?? error.message, readTraceId(error.response?.headers))
  },
)

/** 接口函数手写薄封装，返回值已剥离 Result 外壳。 */
export const request = {
  post<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
    return httpClient.post(url, data, config) as unknown as Promise<T>
  },
  get<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
    return httpClient.get(url, config) as unknown as Promise<T>
  },
}
