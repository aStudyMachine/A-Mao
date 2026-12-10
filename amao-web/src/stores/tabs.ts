import { defineStore } from 'pinia'

export interface TabItem {
  path: string
  title: string
  /** 首页固定，不允许关闭 */
  affix?: boolean
}

export const useTabsStore = defineStore(
  'tabs',
  () => {
    const tabs = ref<TabItem[]>([])
    const active = ref('')

    function open(tab: TabItem): void {
      active.value = tab.path
      if (tabs.value.some((item) => item.path === tab.path)) {
        return
      }
      tabs.value.push(tab)
    }

    /** 关闭页签，返回关闭后应跳转的路径；无需跳转时返回 undefined。 */
    function close(path: string): string | undefined {
      const index = tabs.value.findIndex((item) => item.path === path)
      const target = tabs.value[index]
      if (index < 0 || target?.affix) {
        return undefined
      }
      tabs.value.splice(index, 1)
      if (active.value !== path) {
        return undefined
      }
      const next = tabs.value[index] ?? tabs.value[index - 1]
      active.value = next?.path ?? ''
      return next?.path
    }

    function reset(): void {
      tabs.value = []
      active.value = ''
    }

    return { tabs, active, open, close, reset }
  },
  { persist: { pick: ['tabs'] } },
)
