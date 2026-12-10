/** 后端统一响应体中 `code !== 0` 时抛出的错误，保留 code 与 traceId 便于排障。 */
export class ApiError extends Error {
  readonly code: number
  readonly traceId?: string

  constructor(code: number, message: string, traceId?: string) {
    super(message)
    this.name = 'ApiError'
    this.code = code
    this.traceId = traceId
  }
}
