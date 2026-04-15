<script setup>
import { useTable } from '@/composables'
import { PhX } from '@phosphor-icons/vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { columns, load } from './index'

// selected
const selected = ref()
// 表格参数，{filter:过滤器, refresh:刷新表格}
const { filter, refresh } = useTable()

// 侦听过滤器
watch(() => filter?.deptId, () => refresh())

// 加载数据
const loadData = (params) => {
  params = params || {}
  filter?.deptId && (params.deptId = filter.deptId)
  filter?.keyword && (params.search = filter.keyword)
  return load(params)
}

</script>

<template>
  <s-page title="教师团队" borderless tight>
    <template #aside-right>
      <s-category v-model:active="filter.deptId" type="teacher" title="教师组织" hide-title />
    </template>

    <s-table
      ref="mtable"
      :api="loadData"
      :columns="columns"
      v-model:selected="selected"
      async-loading
    >
    </s-table>
  </s-page>
</template>
