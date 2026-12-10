import type { Ref } from 'vue'

/** 弹窗薄封装：显隐与当前数据。 */
export function useDialog<T>() {
  const visible = ref(false)
  const data = ref<T | null>(null) as Ref<T | null>

  function open(payload: T): void {
    data.value = payload
    visible.value = true
  }

  function close(): void {
    visible.value = false
  }

  return { visible, data, open, close }
}
