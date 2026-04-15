<script setup>
import { useTable } from '@/composables'
import { columns } from './constants'
import useResource from '../index'

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 使用组件功能接口，操作成功更新表格
const api = useResource(() => refresh())

// 数据接口
const loadData = params => {
  params = params || {}
  filter.keyword && (params.keyword = filter.keyword)
  return api.loadResource(params, 'archive')
}
</script>

<template>
  <s-page title="已归档资源">

    <!-- 批量操作 -->
    <template #batch v-if="selected?.length">
      <s-page-batch-bar :total="selected.length">
        <s-button label="批量取消归档" icon="ph-archive" slash @click="api.unarchive(selected)" />
        <s-button label="批量下载" icon="ph-download-simple" :click="() => api.download(selected)" show-loading />
      </s-page-batch-bar>
    </template>

    <!-- 搜索框 -->
    <template #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @change="() => refresh()" />
    </template>

    <s-table
      ref="mtable"
      :api="loadData"
      :columns="columns"
      :default-sort="{ field: 'updateTime' }"
      v-model:selected="selected"
      keep-alive
    >
      <!-- 文件名 -->
      <template #name="{ row }">
        <s-cell-title :title="row.name" @click="api.preview(row)">
          <s-button icon-tip="取消归档" icon="ph-archive" size="small" slash @click="api.unarchive(row)" />
          <s-button icon-tip="下载" icon="ph-download-simple" size="small" :click="() => api.download(row)" show-loading />
        </s-cell-title>
      </template>
    </s-table>
  </s-page>
</template>

<style lang="less" scoped>
</style>
