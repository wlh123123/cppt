<script setup>
import { useTable } from '@/composables'
import { PhX } from '@phosphor-icons/vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { columns, load } from './index'

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 侦听过滤器
watch(() => filter?.deptId, () => refresh(true))

// 加载数据
const loadData = (params) => {
  params = params || {}
  filter?.deptId && (params.deptId = filter.deptId)
  filter?.keyword && (params.search = filter.keyword)
  return load(params)
}

defineExpose({
  validate: () => {
    if (selected.value?.length) {
      return selected.value
    }
    
    MessagePlugin.info({
      content: '请选择教师',
      attach: '#teacherPicker',
    })
    throw undefined
  }
})
</script>

<template>
  <s-page id="teacherPicker" tight>
    <template #aside>
      <s-category v-model:active="filter.deptId" type="teacher" title="教师组织" all-title="全部教师" />
    </template>

    <s-table
      ref="mtable"
      :api="loadData"
      :columns="columns"
      v-model:selected="selected"
      container="#teacherPicker"
      async-loading
    >
    </s-table>
  </s-page>
</template>

<style lang="less" scoped>
.s-page {
  height: 60vh;
  border: 1px solid var(--td-gray-color-3);
  border-radius: 12px;
  overflow: hidden;
  
  :deep(.s-page-content) {
    // overflow: hidden;
  }

  .t-table :deep(.t-table__header) {
    border-top-right-radius: 12px;
  }

  :deep(.t-list__inner) {
    padding: 0 var(--td-comp-paddingLR-l)
  }
  .t-list-item {
    padding: 6px 24px;
    background: var(--td-gray-color-1);
    +.t-list-item { margin-top: 12px }
  }
}
</style>
