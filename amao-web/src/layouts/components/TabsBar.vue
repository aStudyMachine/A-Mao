<script setup lang="ts">
import { useRouter } from 'vue-router'

import { useTabsStore } from '@/stores/tabs'

const router = useRouter()
const tabsStore = useTabsStore()

function handleClick(path: string): void {
  if (path !== tabsStore.active) {
    void router.push(path)
  }
}

function handleClose(path: string): void {
  const next = tabsStore.close(path)
  if (next) {
    void router.push(next)
  }
}
</script>

<template>
  <div class="tabs-bar">
    <div
      v-for="tab in tabsStore.tabs"
      :key="tab.path"
      class="tabs-item"
      :class="{ 'tabs-item--active': tab.path === tabsStore.active }"
      @click="handleClick(tab.path)"
    >
      <span>{{ tab.title }}</span>
      <IconEpClose v-if="!tab.affix" class="tabs-close" @click.stop="handleClose(tab.path)" />
    </div>
  </div>
</template>

<style scoped lang="scss">
@use '../../styles/variables.scss' as vars;

.tabs-bar {
  display: flex;
  align-items: center;
  gap: 4px;
  height: vars.$tabs-height;
  padding: 0 12px;
  overflow-x: auto;
  border-bottom: 1px solid var(--el-border-color);
}

.tabs-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 2px 8px;
  font-size: 12px;
  cursor: pointer;
  border-radius: 4px;

  &--active {
    color: var(--el-color-primary);
    background-color: var(--el-color-primary-light-9);
  }
}

.tabs-close {
  cursor: pointer;
}
</style>
