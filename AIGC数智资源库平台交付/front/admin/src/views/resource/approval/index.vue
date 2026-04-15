<script setup>
import { useTable } from '@/composables'
import { columns } from './constants'
import useResource from '../index'

const props = defineProps({
  inline: Boolean, // 是否内嵌形式
  inlineAction: Object
})

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 使用组件功能接口，操作成功更新表格
const api = useResource(() => refresh())

// 数据接口
const loadData = params => {
  params = params || {}
  filter.keyword && (params.keyword = filter.keyword)
  return api.loadResource(params, 'audit', Boolean(tab.value))
}

// 页面标签
const tabs = [{label: '待批资源', value: 0}, {label: '审批历史', value: 1}]
// 当前选中标签
const tab = ref(0)
// 切换标签重新加载
watch(tab, () => refresh(true))

// 动态控制显示列
const displayColumns = computed(() => {
  return columns.filter(e => {
    return (!e.hasOwnProperty('tab') || e.tab == tab.value) && !(props.inline && e?.inlineHidden)
  }).map(e => e.colKey)
})

defineExpose({ tab })
</script>

<template>
  <!-- 正常样式 -->
  <s-page :tight="inline">
    <template v-if="!inline" #header>
      <s-page-header v-model="tab" :tabs="tabs" />
    </template>

    <!-- 批量操作 -->
    <template v-if="!inline && tab == 0" #batch>
      <t-space :size="8">
        <t-button :disabled="!selected?.length" theme="primary" @click="api.approve(selected)">
          <span>批量通过</span>
          <template #icon><ph-check class="t-icon" /></template>
        </t-button>
        <t-button :disabled="!selected?.length" theme="danger" @click="api.reject(selected)">
          <span>批量拒绝</span>
          <template #icon><ph-x class="t-icon" /></template>
        </t-button>
      </t-space>
    </template>

    <!-- 搜索框 -->
    <template v-if="!inline" #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @change="() => refresh()" />
    </template>

    <!-- 内嵌样式 -->
    <div v-if="inline" class="page-approval-header">
      <div class="page-approval-header-tabs">
        <t-radio-group v-model="tab" :options="tabs" theme="button" variant="default-filled" />
      </div>
      <template v-if="tab == 0 && selected?.length">
        <s-button label="批量通过" theme="primary" size="small" @click="api.approve(selected)" />
        <s-button label="批量拒绝" theme="danger" size="small" @click="api.reject(selected)" />
      </template>
    </div>

    <div :class="{'page-approval-table': inline}">
      <s-table
        ref="mtable"
        :api="loadData"
        :columns="columns"
        v-model:selected="selected"
        v-model:displayColumns="displayColumns"
        :default-sort="{ field: tab === 0 ? 'createTime' : 'auditTime' }"
        :size="inline ? 'small' : ''"
        keep-alive
      >
        <!-- 文件名 -->
        <template #name="{ row }">
          <s-cell-title :title="row.name" @click="api.preview(row)"></s-cell-title>
        </template>
        <!-- 操作区 -->
        <template #action="{ row }">
          <s-button label="通过" @click="api.approve(row)" theme="primary" size="small" />
          <s-button label="拒绝" @click="api.reject(row)" theme="danger" size="small" />
        </template>
      </s-table>
    </div>
  </s-page>
</template>

<style lang="less" scoped>
.page-approval {
  &-header {
    display: flex;
    align-items: flex-end;
    gap: 8px;
    margin-bottom: 12px;
    padding-right: 12px;
    &-tabs {
      flex: 1;
    }
  }
  &-table {
    border: 1px solid var(--td-gray-color-3);
    border-radius: 12px;
    overflow: hidden;
  }
}
</style>
