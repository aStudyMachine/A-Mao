<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'

import { useAppStore } from '@/stores/app'
import { usePermissionStore } from '@/stores/permission'

import SidebarItem from './SidebarItem.vue'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const permissionStore = usePermissionStore()

function handleSelect(path: string): void {
  if (path !== route.path) {
    void router.push(path)
  }
}
</script>

<template>
  <aside class="sidebar" :class="{ 'sidebar--collapsed': appStore.sidebarCollapsed }">
    <div class="sidebar-title">A-Mao</div>
    <el-menu
      :default-active="route.path"
      :collapse="appStore.sidebarCollapsed"
      :collapse-transition="false"
      @select="handleSelect"
    >
      <SidebarItem v-for="menu in permissionStore.menus" :key="menu.path" :menu="menu" />
    </el-menu>
  </aside>
</template>

<style scoped lang="scss">
@use '../../styles/variables.scss' as vars;

.sidebar {
  flex-shrink: 0;
  width: vars.$sidebar-width;
  overflow: hidden;
  border-right: 1px solid var(--el-border-color);
  transition: width 0.2s ease;

  &--collapsed {
    width: vars.$sidebar-collapsed-width;
  }
}

.sidebar-title {
  display: flex;
  align-items: center;
  justify-content: center;
  height: vars.$header-height;
  font-weight: 600;
}
</style>
