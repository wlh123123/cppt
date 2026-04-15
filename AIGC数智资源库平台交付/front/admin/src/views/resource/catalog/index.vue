<script setup>
import { columns, options } from './constants'
import { useTable } from '@/composables'
import useCatalog from './index'

// 表格参数，{STable:表格组件, selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 使用组件功能接口
const api = useCatalog(() => refresh(true))

// 数据接口
const loadData = (params, force) => {
  params = params || {}
  filter.keyword && (params.keyword = filter.keyword)
  return api.load(params, force)
}
</script>

<template>
  <s-page title="编目管理">

    <!-- 快捷操作 -->
    <template #quick>
      <t-button theme="primary" @click="api.add()">
        <template #icon><ph-plus weight="bold" class="t-icon" /></template>
        <span>新建编目</span>
      </t-button>
    </template>

    <!-- 批量操作 -->
    <template #batch v-if="selected?.length">
      <s-page-batch-bar :total="selected.length">
        <s-button label="批量删除" icon="ph-trash" @click="api.remove(selected)" />
      </s-page-batch-bar>
    </template>

    <!-- 搜索框 -->
    <template #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @typing="() => refresh()" />
    </template>

    <s-table
      ref="mtable"
      :api="loadData"
      :columns="columns"
      v-model:selected="selected"
      keep-alive
    >
      <!-- 编目名称 -->
      <template #name="{ row }">
        <s-cell-title :title="row.name" @click="api.edit(row)">
          <s-button icon-tip="编辑" icon="ph-pencil-simple-line" size="small" @click="api.edit(row)" />
          <!-- 因为更多只有删除，可以注释【更多】启用【删除】按钮 -->
          <!-- <s-button icon-tip="删除" icon="ph-trash" @click="api.remove(row)" /> -->
          <t-dropdown :options="options" trigger="click" @click="api.remove(row)">
            <s-button icon-tip="更多" icon="ph-dots-three" size="small" />
          </t-dropdown>
        </s-cell-title>
      </template>
    </s-table>
  </s-page>
</template>

<style lang="less" scoped>
</style>
