import { request } from './request'

/** 上传接入点：后端暂无上传端点，接入前需先补后端接口（见 TODO.md）。 */
export function uploadFile(url: string, file: File, fieldName = 'file'): Promise<unknown> {
  const form = new FormData()
  form.append(fieldName, file)
  return request.post(url, form)
}
