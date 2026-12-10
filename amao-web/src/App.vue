<script setup lang="ts">
import { currentLocale, elementPlusLocales } from '@/locales'

const elementLocale = elementPlusLocales[currentLocale]
</script>

<template>
  <el-config-provider :locale="elementLocale">
    <router-view />
  </el-config-provider>
</template>
