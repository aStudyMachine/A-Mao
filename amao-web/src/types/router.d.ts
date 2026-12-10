import 'vue-router'

declare module 'vue-router' {
  interface RouteMeta {
    /** 菜单、面包屑与页签标题 */
    title?: string
    /** 菜单图标，Iconify 名称，如 ep:setting */
    icon?: string
    /** 访问所需权限标识，缺省表示登录即可访问 */
    permissions?: string[]
    /** 无需登录即可访问 */
    public?: boolean
  }
}
