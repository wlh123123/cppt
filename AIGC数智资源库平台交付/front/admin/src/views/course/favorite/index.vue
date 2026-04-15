<script setup>
import { useTable } from '@/composables'
import { getChannel, columns, options } from '../constants'
import useCourse from '../index'

// 频道：课程/微课
const channel = getChannel()

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()
// watch(() => filter?.categoryId, () => refresh())

// 使用组件功能接口，操作成功更新表格
const api = useCourse(channel, () => refresh())

const categoryId = ref()
watch(categoryId, () => refresh(true))

// 数据接口
const loadData = (params) => {
  params = params || {}
  filter.keyword && (params.keyword = filter.keyword)
  categoryId.value && (params.categoryId = categoryId.value)
  return api.load(params)
}
</script>

<template>
  <s-page v-if="channel?.name" :title="`${channel.title}管理`" borderless>

    <!-- 快捷操作 -->
    <template #quick>
      <t-button theme="primary" @click="api.add(categoryId)">
        <template #icon><ph-plus weight="bold" class="t-icon" /></template>
        <span>新建{{channel.title}}</span>
      </t-button>
    </template>

    <!-- 批量操作 -->
    <template #batch v-if="selected?.length">
      <s-page-batch-bar :total="selected.length">
        <s-button label="批量移动" icon="ph-arrow-u-up-right" @click="api.move(selected)" />
        <s-button label="批量删除" icon="ph-trash-simple" danger @click="api.remove(selected)" />
      </s-page-batch-bar>
    </template>
    
    <!-- 搜索框 -->
    <template #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @change="() => refresh()" />
    </template>

    <template #aside>
      <s-category v-model:active="categoryId" :type="channel.name" :title="channel.title" type-name="分类" :all-title="`全部${channel.title}`" :editable="$hasRole('admin')" />
    </template>

    <s-table
      ref="mtable"
      :api="loadData"
      :columns="columns(channel.title)"
      :default-sort="{ field: 'updateTime' }"
      v-model:selected="selected"
      keep-alive
    >
      <!-- 文件名 -->
      <template #name="{ row }">
        <s-cell-title :title="row.name" @click="api.view(row)">
          <s-button icon-tip="编辑" icon="ph-pencil-simple-line" size="small" @click="api.edit(row)" />
          <!-- <s-button icon-tip="数据" icon="ph-chart-line" size="small" @click="api.view(row)" /> -->
          <t-dropdown :options="options" :max-column-width="200" trigger="click" @click="(e) => api[e.value](row)">
            <s-button icon-tip="更多" icon="ph-dots-three" size="small" />
          </t-dropdown>
        </s-cell-title>
      </template>
    </s-table>
  </s-page>
</template>

<style lang="less" scoped>
</style>
