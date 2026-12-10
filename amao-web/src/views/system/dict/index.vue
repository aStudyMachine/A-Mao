<script setup lang="ts">
import { useI18n } from 'vue-i18n'

import { listDictValues, type DictValue } from '@/api/system'
import { useDialog } from '@/composables/useDialog'
import { useTable } from '@/composables/useTable'

const { t } = useI18n()

const { rows, loading, error, query, load } = useTable<DictValue, { dictKey: string }>({
  fetch: (params, signal) => listDictValues(params, { signal }),
  defaultQuery: { dictKey: 'demo_status' },
})

const {
  visible: detailVisible,
  data: detailData,
  open: openDetail,
} = useDialog<DictValue>()

onMounted(() => {
  void load()
})
</script>

<template>
  <el-card>
    <el-form :inline="true" :model="query" @submit.prevent="load()">
      <el-form-item :label="t('dict.dictKey')">
        <el-input v-model="query.dictKey" clearable />
      </el-form-item>
      <el-form-item>
        <el-button
          v-permission="'sys:dict:list'"
          type="primary"
          :loading="loading"
          @click="load()"
        >
          {{ t('dict.query') }}
        </el-button>
      </el-form-item>
    </el-form>

    <el-alert v-if="error" :title="error" type="error" :closable="false" />

    <el-table v-loading="loading" :data="rows" border>
      <el-table-column prop="id" :label="t('dict.id')" width="120" />
      <el-table-column prop="dictKey" :label="t('dict.dictKey')" />
      <el-table-column prop="value" :label="t('dict.value')" />
      <el-table-column :label="t('dict.detail')" width="120">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">{{ t('dict.detail') }}</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="detailVisible" :title="t('dict.detail')" width="420px">
      <el-descriptions v-if="detailData" :column="1" border>
        <el-descriptions-item :label="t('dict.id')">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item :label="t('dict.dictKey')">
          {{ detailData.dictKey }}
        </el-descriptions-item>
        <el-descriptions-item :label="t('dict.value')">{{ detailData.value }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </el-card>
</template>
