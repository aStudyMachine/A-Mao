import elementPlusZhCn from 'element-plus/es/locale/lang/zh-cn'
import { createI18n } from 'vue-i18n'

import zhCN from './zh-CN'

export type LocaleKey = 'zh-CN'

/** 首版仅中文；新增语言时在此登记并同步 messages。 */
export const currentLocale: LocaleKey = 'zh-CN'

/** UI 库语言包统一入口，避免页面各自引入。 */
export const elementPlusLocales = { 'zh-CN': elementPlusZhCn }

export const i18n = createI18n({
  legacy: false,
  locale: currentLocale,
  fallbackLocale: currentLocale,
  messages: { 'zh-CN': zhCN },
})
