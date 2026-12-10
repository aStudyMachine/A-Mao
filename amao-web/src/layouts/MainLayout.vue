<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'

import RouteProgress from '@/components/RouteProgress.vue'
import { useAppStore } from '@/stores/app'
import { useTabsStore } from '@/stores/tabs'
import { useUserStore } from '@/stores/user'
import { clearSession } from '@/utils/session'

import Breadcrumb from './components/Breadcrumb.vue'
import Sidebar from './components/Sidebar.vue'
import TabsBar from './components/TabsBar.vue'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const tabsStore = useTabsStore()
const userStore = useUserStore()
const { t } = useI18n()

const predefineColors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']

const darkModel = computed({
  get: () => appStore.dark,
  set: (value: boolean) => appStore.setDark(value),
})

const themeColorModel = computed({
  get: () => appStore.themeColor,
  set: (value: string) => appStore.setThemeColor(value),
})

watch(
  () => route.path,
  () => {
    const title = route.meta.title
    if (title && route.name !== 'Root') {
      tabsStore.open({ path: route.path, title, affix: route.path === '/dashboard' })
    }
  },
  { immediate: true },
)

async function handleLogout(): Promise<void> {
  await userStore.logout()
  clearSession(router)
  await router.replace({ name: 'Login' })
}

function handleCommand(command: string): void {
  if (command === 'logout') {
    void handleLogout()
  }
}
</script>

<template>
  <div class="layout">
    <RouteProgress />
    <Sidebar />
    <div class="layout-main">
      <header class="layout-header">
        <el-button text @click="appStore.toggleSidebar()">
          <IconEpExpand v-if="appStore.sidebarCollapsed" />
          <IconEpFold v-else />
        </el-button>
        <Breadcrumb />
        <div class="layout-actions">
          <el-switch v-model="darkModel" :active-text="t('common.dark')" />
          <el-color-picker v-model="themeColorModel" :predefine="predefineColors" />
          <el-dropdown @command="handleCommand">
            <span class="layout-user">
              {{ userStore.userInfo?.realName ?? userStore.userInfo?.username }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">{{ t('common.logout') }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <TabsBar />
      <main class="layout-content">
        <router-view v-slot="{ Component, route: current }">
          <keep-alive>
            <component :is="Component" :key="current.path" />
          </keep-alive>
        </router-view>
      </main>
    </div>
  </div>
</template>

<style scoped lang="scss">
@use '../styles/variables.scss' as vars;

.layout {
  display: flex;
  height: 100%;
  min-width: 1280px;
}

.layout-main {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
}

.layout-header {
  display: flex;
  align-items: center;
  gap: 12px;
  height: vars.$header-height;
  padding: 0 16px;
  border-bottom: 1px solid var(--el-border-color);
}

.layout-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.layout-user {
  cursor: pointer;
}

.layout-content {
  flex: 1;
  min-height: 0;
  padding: 16px;
  overflow: auto;
}
</style>
