<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
const progress = ref(0)
const visible = ref(false)

const removeBeforeEach = router.beforeEach(() => {
  visible.value = true
  progress.value = 20
  return true
})

const removeAfterEach = router.afterEach(() => {
  progress.value = 100
  window.setTimeout(() => {
    visible.value = false
    progress.value = 0
  }, 300)
})

onUnmounted(() => {
  removeBeforeEach()
  removeAfterEach()
})
</script>

<template>
  <div v-if="visible" class="route-progress" :style="{ width: `${progress}%` }" />
</template>

<style scoped lang="scss">
.route-progress {
  position: fixed;
  top: 0;
  left: 0;
  z-index: 3000;
  height: 2px;
  background-color: var(--el-color-primary);
  transition: width 0.2s ease;
}
</style>
