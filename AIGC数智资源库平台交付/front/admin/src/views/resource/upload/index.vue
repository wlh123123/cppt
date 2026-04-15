<script setup>
import { useTable } from '@/composables'
import { columns, options } from './constants'
import useResource from '../index'

const props = defineProps({
  inline: Boolean, // 是否内嵌形式
})

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 使用组件功能接口，操作成功更新表格
const api = useResource(() => refresh())

// 数据接口
const loadData = params => {
  params = params || {}
  filter.keyword && (params.keyword = filter.keyword)
  return api.loadResource(params, 'upload', Boolean(tab.value))
}

// 页面标签
const tabs = [{label: '待审批', value: 0}, {label: '已审批', value: 1}]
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
</script>

<template>
  <s-page :tight="inline">
    <template v-if="!inline" #header>
      <s-page-header v-model="tab" :tabs="tabs" />
    </template>

    <!-- 批量操作 -->
    <template #batch v-if="!inline && tab == 0 && selected?.length">
      <s-page-batch-bar :total="selected.length">
        <s-button label="批量下载" icon="ph-download-simple" :click="() => api.download(selected)" show-loading />
        <s-button label="批量删除" icon="ph-trash" @click="api.remove(selected)" />
      </s-page-batch-bar>
    </template>

    <!-- 搜索框 -->
    <template v-if="!inline" #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @change="() => refresh()" />
    </template>

    <!-- 内嵌样式 -->
    <div v-if="inline" class="page-upload-header">
      <div class="page-upload-header-tabs">
        <t-radio-group v-model="tab" :options="tabs" theme="button" variant="default-filled" />
      </div>
      <!-- <template v-if="tab == 0 && selected?.length">
        <s-button label="批量下载"  theme="primary" size="small" :click="() => api.download(selected)" show-loading />
        <s-button label="批量删除"  theme="danger" size="small" @click="api.remove(selected)" />
      </template> -->
    </div>

    <div :class="{'page-upload-table': inline}">
      <s-table
        ref="mtable"
        :api="loadData"
        :columns="columns"
        :default-sort="{ field: tab === 0 ? 'createTime' : 'auditTime' }"
        v-model:selected="selected"
        v-model:displayColumns="displayColumns"
        :size="inline ? 'small' : ''"
        keep-alive
      >
        <!-- 文件名 -->
        <template #name="{ row }">
          <s-cell-title :title="row.name" @click="api.preview(row)">
            <template v-if="!inline">
              <s-button icon-tip="下载" icon="ph-download-simple" size="small" :click="() => api.download(row)" show-loading />
              <t-dropdown :options="options" trigger="click" @click="api.remove(row)">
                <s-button icon-tip="更多" icon="ph-dots-three" size="small" />
              </t-dropdown>
            </template>
          </s-cell-title>
        </template>

        <!-- 操作区 -->
        <template #action="{ row }">
          <s-button label="催办" theme="primary" size="small" />
        </template>
      </s-table>
    </div>
  </s-page>
</template>

<style lang="less" scoped>
.page-upload {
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
