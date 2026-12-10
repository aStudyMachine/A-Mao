<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'

const router = useRouter()
const { t } = useI18n()
</script>

<template>
  <div class="error-page">
    <el-result icon="warning" title="403" :sub-title="t('error.forbidden')">
      <template #extra>
        <el-button type="primary" @click="router.push('/')">{{ t('common.backHome') }}</el-button>
      </template>
    </el-result>
  </div>
</template>

<style scoped lang="scss">
.error-page {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}
</style>
