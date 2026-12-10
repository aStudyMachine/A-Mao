<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'

import { useForm } from '@/composables/useForm'
import { useUserStore } from '@/stores/user'
import { ApiError } from '@/utils/error'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const { t } = useI18n()

const { model } = useForm({ username: '', password: '' })
const loading = ref(false)
const errorMessage = ref('')

async function handleSubmit(): Promise<void> {
  loading.value = true
  errorMessage.value = ''
  try {
    await userStore.login({ ...model })
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    await router.replace(redirect)
  } catch (err) {
    errorMessage.value = err instanceof ApiError ? err.message : t('login.failed')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login">
    <el-card class="login-card">
      <template #header>
        <div class="login-title">{{ t('login.title') }}</div>
      </template>
      <el-form :model="model" label-position="top" @submit.prevent="handleSubmit()">
        <el-form-item :label="t('login.username')">
          <el-input v-model="model.username" autocomplete="username" />
        </el-form-item>
        <el-form-item :label="t('login.password')">
          <el-input
            v-model="model.password"
            type="password"
            show-password
            autocomplete="current-password"
            @keyup.enter="handleSubmit()"
          />
        </el-form-item>
        <el-alert
          v-if="errorMessage"
          :title="errorMessage"
          type="error"
          :closable="false"
          class="login-alert"
        />
        <el-button type="primary" class="login-submit" :loading="loading" @click="handleSubmit()">
          {{ t('login.submit') }}
        </el-button>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.login {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.login-card {
  width: 380px;
}

.login-title {
  text-align: center;
  font-weight: 600;
}

.login-alert {
  margin-bottom: 12px;
}

.login-submit {
  width: 100%;
}
</style>
