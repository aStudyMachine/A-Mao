import dayjs from 'dayjs'

export const DATE_TIME_FORMAT = 'YYYY-MM-DD HH:mm:ss'

/** 后端时间统一为 yyyy-MM-dd HH:mm:ss（见 docs/配置与接口参考.md）。 */
export function formatDateTime(value: string | number | Date): string {
  return dayjs(value).format(DATE_TIME_FORMAT)
}
