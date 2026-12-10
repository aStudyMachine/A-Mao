<script setup lang="ts">
import type { Component } from 'vue'

import IconCollection from '~icons/ep/collection'
import IconHomeFilled from '~icons/ep/home-filled'
import IconSetting from '~icons/ep/setting'

const props = defineProps<{ name?: string }>()

const icons: Record<string, Component> = {
  'ep:collection': IconCollection,
  'ep:home-filled': IconHomeFilled,
  'ep:setting': IconSetting,
}

const icon = computed(() => (props.name ? icons[props.name] : undefined))
</script>

<template>
  <el-icon v-if="icon">
    <component :is="icon" />
  </el-icon>
</template>
