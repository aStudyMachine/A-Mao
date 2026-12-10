import { defineStore } from 'pinia'

import { applyThemeColor } from '@/utils/theme'

export const DEFAULT_THEME_COLOR = '#409eff'

export const useAppStore = defineStore(
  'app',
  () => {
    const sidebarCollapsed = ref(false)
    const dark = ref(false)
    const themeColor = ref(DEFAULT_THEME_COLOR)

    function toggleSidebar(): void {
      sidebarCollapsed.value = !sidebarCollapsed.value
    }

    function setDark(value: boolean): void {
      dark.value = value
    }

    function setThemeColor(color: string): void {
      themeColor.value = color
    }

    watchEffect(() => {
      document.documentElement.classList.toggle('dark', dark.value)
    })

    watchEffect(() => {
      applyThemeColor(themeColor.value)
    })

    return { sidebarCollapsed, dark, themeColor, toggleSidebar, setDark, setThemeColor }
  },
  { persist: { pick: ['sidebarCollapsed', 'dark', 'themeColor'] } },
)
