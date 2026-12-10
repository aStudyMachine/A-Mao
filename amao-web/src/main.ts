import 'element-plus/theme-chalk/dark/css-vars.css'
import './styles/tailwind.css'
import './styles/index.scss'

import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import { createApp } from 'vue'

import App from './App.vue'
import { setupPermissionDirective } from './directives/permission'
import { i18n } from './locales'
import router from './router'
import { setupRouterGuard } from './router/guard'
import { clearSession } from './utils/session'
import { setUnauthorizedHandler } from './utils/request'

const app = createApp(App)
const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)

app.use(pinia)
app.use(i18n)

setUnauthorizedHandler(() => {
  clearSession(router)
  void router.replace({
    name: 'Login',
    query: { redirect: router.currentRoute.value.fullPath },
  })
})

setupRouterGuard(router)
app.use(router)
setupPermissionDirective(app)

app.mount('#app')
