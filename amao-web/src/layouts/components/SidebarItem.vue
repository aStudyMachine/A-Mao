<script setup lang="ts">
import MenuIcon from '@/components/MenuIcon.vue'
import type { MenuNode } from '@/router/routes'

defineOptions({ name: 'SidebarItem' })

defineProps<{ menu: MenuNode }>()
</script>

<template>
  <el-sub-menu v-if="menu.children?.length" :index="menu.path">
    <template #title>
      <MenuIcon :name="menu.icon" />
      <span>{{ menu.title }}</span>
    </template>
    <SidebarItem v-for="child in menu.children" :key="child.path" :menu="child" />
  </el-sub-menu>
  <el-menu-item v-else :index="menu.path">
    <MenuIcon :name="menu.icon" />
    <template #title>{{ menu.title }}</template>
  </el-menu-item>
</template>
