/** 图表接入点：首版无页面，调用方按需动态 import 本模块后再使用。 */
export async function createChart(el: HTMLElement, option: Record<string, unknown>) {
  const { init } = await import('echarts')
  const chart = init(el)
  chart.setOption(option)
  return chart
}
