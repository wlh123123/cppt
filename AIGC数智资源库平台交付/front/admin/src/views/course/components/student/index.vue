<script setup>
import { useTable } from '@/composables'
import { PhX } from '@phosphor-icons/vue'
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
    
    MessagePlugin.warning({
      content: '请选择学生',
      attach: '#studentPicker',
    })
    throw undefined
  }
})
</script>

<template>
  <s-page id="studentPicker" tight>
    <template #aside>
      <s-category v-model:active="filter.deptId" type="student" title="学生组织" all-title="全部学生"/>
    </template>

    <!-- 批量操作 -->
    <!-- <template #batch v-if="selected?.length">
      <div v-if="selected.length">已选 {{ selected.length }} 项</div>
    </template> -->

    <!-- 搜索框 -->
    <!-- <template #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @change="() => refresh()" />
    </template> -->

    <s-table
      ref="mtable"
      :api="loadData"
      :columns="columns"
      v-model:selected="selected"
      container="#studentPicker"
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
