/** 表单模型薄封装：模型与重置。 */
export function useForm<T extends object>(initial: T) {
  const model = reactive({ ...initial }) as T

  function reset(): void {
    Object.assign(model, initial)
  }

  return { model, reset }
}
