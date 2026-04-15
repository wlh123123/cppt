<script setup>
import { useTable } from '@/composables'
import { columns, options } from './constants'
import useLabel from './index'

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 使用组件功能接口
const api = useLabel(() => refresh(true))

// 数据接口
const loadData = (params, force) => {
  params = params || {}
  filter.keyword && (params.keyword = filter.keyword)
  return api.load(params, force)
}

// 收展全部
const expandAll = ref()
const expand = () => expandAll.value = !expandAll.value
</script>

<template>
  <s-page title="标签管理">

    <!-- 快捷操作 -->
    <template #quick>
      <t-button theme="primary" @click="api.add()">
        <template #icon><ph-plus weight="bold" class="t-icon" /></template>
        <span>新建标签</span>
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
      :scroll="{ type: 'virtual' }"
      v-model:selected="selected"
      check-strictly
      expand-tree-node-on-click 
      :expand-all="expandAll"
      keep-alive
      is-tree
    >
      <template #label-title>
        <a @click="expand()">
          <t-space :size="8" align="center">
            <ph-caret-down v-if="expandAll" weight="fill" class="t-icon" style="font-size: .75em" />
            <ph-caret-right v-else weight="fill" class="t-icon" style="font-size: .75em" />
            <span>标签名称</span>
          </t-space>
        </a>
      </template>
      <!-- 标签名称 -->
      <template #name="{ row }">
        <s-cell-title>
          <template #title>
            <t-tag :color="row.color" variant="light" >{{ row.name }}</t-tag>
          </template>
          <s-button icon-tip="添加子标签" icon="ph-plus-circle" size="small" @click="api.add(row)" />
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
