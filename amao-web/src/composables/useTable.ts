import type { Ref } from 'vue'

export interface UseTableOptions<T, Q extends object> {
  /** 拉取数据的接口函数，query 为当前查询条件 */
  fetch: (query: Q, signal: AbortSignal) => Promise<T[]>
  defaultQuery: Q
}

/** 列表页薄封装：查询条件、加载态、错误信息与请求取消。 */
export function useTable<T, Q extends object>(options: UseTableOptions<T, Q>) {
  const rows = ref<T[]>([]) as Ref<T[]>
  const loading = ref(false)
  const error = ref('')
  const query = reactive({ ...options.defaultQuery }) as Q
  let controller: AbortController | null = null

  async function load(): Promise<void> {
    controller?.abort()
    const current = new AbortController()
    controller = current
    loading.value = true
    error.value = ''
    try {
      const result = await options.fetch({ ...query } as Q, current.signal)
      if (current.signal.aborted) {
        return
      }
      rows.value = result
    } catch (err) {
      if (current.signal.aborted) {
        return
      }
      error.value = err instanceof Error ? err.message : String(err)
    } finally {
      if (!current.signal.aborted) {
        loading.value = false
      }
    }
  }

  function resetQuery(): void {
    Object.assign(query, options.defaultQuery)
  }

  return { rows, loading, error, query, load, resetQuery }
}
