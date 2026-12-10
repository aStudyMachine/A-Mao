const PRIMARY_LIGHT_LEVELS = [3, 5, 7, 8, 9]
const WHITE: [number, number, number] = [255, 255, 255]
const BLACK: [number, number, number] = [0, 0, 0]

function parseHex(color: string): [number, number, number] {
  const hex = color.replace('#', '')
  const full = hex.length === 3 ? hex.replace(/(.)/g, '$1$1') : hex
  const channel = (offset: number) => Number.parseInt(full.slice(offset, offset + 2), 16)
  return [channel(0), channel(2), channel(4)]
}

function mix(color: string, target: [number, number, number], weight: number): string {
  const [r, g, b] = parseHex(color)
  const blend = (from: number, to: number) => Math.round(from + (to - from) * weight)
  return `rgb(${blend(r, target[0])}, ${blend(g, target[1])}, ${blend(b, target[2])})`
}

/** 覆盖 Element Plus 主题色变量（主色与亮/暗梯度）。 */
export function applyThemeColor(color: string): void {
  const root = document.documentElement
  root.style.setProperty('--el-color-primary', color)
  PRIMARY_LIGHT_LEVELS.forEach((level) => {
    root.style.setProperty(
      `--el-color-primary-light-${level}`,
      mix(color, WHITE, level / 10),
    )
  })
  root.style.setProperty('--el-color-primary-dark-2', mix(color, BLACK, 0.2))
}
