import { describe, expect, it, vi } from 'vitest'

import { useTable } from './useTable'

describe('useTable', () => {
  it('加载成功后写入 rows 并结束加载态', async () => {
    const fetch = vi.fn().mockResolvedValue([{ id: 1 }])
    const table = useTable({ fetch, defaultQuery: { dictKey: 'demo_status' } })

    await table.load()

    expect(table.rows.value).toEqual([{ id: 1 }])
    expect(table.loading.value).toBe(false)
    expect(table.error.value).toBe('')
    expect(fetch).toHaveBeenCalledWith({ dictKey: 'demo_status' }, expect.any(AbortSignal))
  })

  it('加载失败时记录错误信息', async () => {
    const fetch = vi.fn().mockRejectedValue(new Error('网络异常'))
    const table = useTable({ fetch, defaultQuery: { dictKey: 'a' } })

    await table.load()

    expect(table.error.value).toBe('网络异常')
    expect(table.loading.value).toBe(false)
  })

  it('重置查询条件回到默认值', async () => {
    const fetch = vi.fn().mockResolvedValue([])
    const table = useTable({ fetch, defaultQuery: { dictKey: 'demo_status' } })

    table.query.dictKey = 'changed'
    table.resetQuery()

    expect(table.query.dictKey).toBe('demo_status')
  })
})
