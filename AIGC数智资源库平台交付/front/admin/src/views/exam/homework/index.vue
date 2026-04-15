<script setup>
import { PhPlus } from "@phosphor-icons/vue"
import { useTable } from '@/composables'
import { columns, popupColumns, options } from './constants'
import useHomework from './index'

// 引用详情
import ReferenceView from './components/reference.vue'

const props = defineProps({
  popup: Boolean, //是否弹窗
  selectedIds: Array, // 已经选过的作业
})

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 使用组件功能接口，操作成功更新表格
const api = useHomework(() => refresh())

// 选中分类
const categoryId = ref()
watch(categoryId, () => refresh(true))

// 数据接口
const loadData = params => {
  params = params || {}
  filter.keyword && (params.keyword = filter.keyword)
  categoryId.value && (params.categoryId = categoryId.value)
  return api.load(params, props.selectedIds)
}

// ---- 以下是固定表达，无需更改
const validate = () => {
  if (!selected.value.length) throw undefined
  return selected.value
}
defineExpose({ validate })
</script>

<template>
  <!-- 弹窗界面 -->
  <s-page v-if="popup" id="homework-picker" tight class="popup">
    <template #aside>
      <s-category v-model:active="categoryId" type="homework" title="作业分组" all-title="全部作业" />
    </template>
    <s-table
      ref="mtable"
      container="#homework-picker"
      :api="loadData"
      :columns="popupColumns"
      :default-sort="{ field: 'updateTime' }"
      v-model:selected="selected"
      async-loading
    >
    </s-table>
  </s-page>

  <!-- 正常页面 -->
  <s-page v-else title="作业库" borderless>

    <!-- 快捷操作 -->
    <template #quick>
      <t-button theme="primary" @click="api.create(categoryId)">
        <template #icon><ph-plus weight="bold" class="t-icon" /></template>
        <span>新建作业</span>
      </t-button>
      <!-- <t-button theme="default" variant="outline">
        <span>Excel导入</span>
      </t-button> -->
    </template>

    <!-- 批量操作 -->
    <template #batch v-if="selected?.length">
      <s-page-batch-bar :total="selected.length">
        <s-button label="批量移动" icon="ph-arrow-u-up-right" @click="api.move(selected)" />
        <s-button label="批量复制" icon="ph-copy-simple" @click="api.copy(selected)" />
        <s-button label="批量删除" icon="ph-trash-simple" danger @click="api.remove(selected)" />
      </s-page-batch-bar>
    </template>
    
    <!-- 搜索框 -->
    <template #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @change="() => refresh()" />
    </template>

    <template #aside>
      <s-category v-model:active="categoryId" type="homework" title="作业" type-name="分组" all-title="全部作业" :editable="$hasRole('admin')" />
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
          <!-- <template #title-extra>
            <div>{{ row.homeworkContent }}</div>
          </template> -->
          <!-- <s-button icon-tip="预览" icon="ph-eye" size="small" @click="api.preview(row)" /> -->
          <s-button icon-tip="编辑" icon="ph-pencil-simple-line" size="small" @click="api.edit(row)" />
          <t-dropdown :options="options" :max-column-width="200" trigger="click" @click="(e) => api[e.value](row)">
            <s-button icon-tip="更多" icon="ph-dots-three" size="small" />
          </t-dropdown>
        </s-cell-title>
      </template>
      <template #reference="{ row }">
        <reference-view :homework="row" />
      </template>
    </s-table>
  </s-page>
</template>

<style lang="less" scoped>
.s-page {
  &.popup {
    height: 60vh;
    border: 1px solid var(--td-gray-color-3);
    border-radius: 12px;
    overflow: hidden;
    .t-table :deep(.t-table__header) {
      border-top-right-radius: 12px;
    }
  }

  .title {
    overflow: hidden;
    white-space: nowrap;  
    text-overflow: ellipsis; 
  }
}
</style>
