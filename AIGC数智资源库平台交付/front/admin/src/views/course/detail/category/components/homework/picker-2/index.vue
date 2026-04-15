<script setup>
import { useTable } from '@/composables'
import { PhX } from '@phosphor-icons/vue'
import { columns, load } from './index'

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 侦听过滤器
watch(() => filter?.categoryId, () => refresh())

// 加载数据
const loadData = (params) => {
  params = params || {}
  filter?.keyword && (params.search = filter.keyword)
  // @todo groupId需要改
  filter.categoryId && (params.groupId = filter.categoryId)
  return load(params)
}

defineExpose({
  validate: () => {
    if (selected.value?.length) {
      return selected.value
    }
    
    MessagePlugin.info('请选择作业')
    throw undefined
  }
})
</script>

<template>
  <s-page id="course-homework" tight>
    <template #aside>
      <s-category v-model:active="filter.categoryId" type="homework" title="作业分类" all-title="全部作业" width="180px" />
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
      v-if="filter.categoryId"
      ref="mtable"
      :api="loadData"
      :columns="columns"
      :default-sort="{ field: 'updateTime' }"
      v-model:selectedId="selected"
      container="#course-homework"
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
