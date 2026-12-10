<script setup lang="ts">
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
</script>

<template>
  <el-card>
    <template #header>A-Mao 管理后台</template>
    <el-descriptions :column="1" border>
      <el-descriptions-item label="当前用户">
        {{ userStore.userInfo?.realName ?? userStore.userInfo?.username }}
      </el-descriptions-item>
      <el-descriptions-item label="角色">
        {{ userStore.roles.join('、') || '-' }}
      </el-descriptions-item>
      <el-descriptions-item label="权限标识">
        {{ userStore.permissions.join('、') || '-' }}
      </el-descriptions-item>
    </el-descriptions>
  </el-card>
</template>
