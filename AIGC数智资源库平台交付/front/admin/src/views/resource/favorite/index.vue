<script setup>
import { useTable } from '@/composables'
import { columns } from './constants'
import useResource from '../index'

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 使用组件功能接口
const api = useResource(() => refresh())

// 数据接口
const loadData = params => {
  params = params || {}
  filter.keyword && (params.keyword = filter.keyword)
  if (!params?.sortField) {
    params.sortField = 'createTime'
    params.sortOrder = 0
  }
  return api.loadResource(params, 'favorite')
}
</script>

<template>
  <s-page title="我的收藏">

    <!-- 批量操作 -->
    <template #batch v-if="selected?.length">
      <s-page-batch-bar :total="selected.length">
        <s-button label="批量取消收藏" icon="ph-star" show-loading slash @click="api.unfavorite(selected)" />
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
      v-model:selected="selected"
      keep-alive
    >
      <!-- 文件名 -->
      <template #name="{ row }">
        <s-cell-title :title="row.name" @click="api.preview(row)">
          <s-button icon-tip="取消收藏" icon="ph-star" size="small" slash @click="api.unfavorite(row)" />
          <s-button icon-tip="下载" icon="ph-download-simple" size="small" :click="() => api.download(row)" show-loading />
        </s-cell-title>
      </template>
    </s-table>
  </s-page>
</template>

<style lang="less" scoped>
</style>
