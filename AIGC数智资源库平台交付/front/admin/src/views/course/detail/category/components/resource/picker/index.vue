<script setup>
import { useTable } from '@/composables'
import { PhFolderSimple } from '@phosphor-icons/vue'
import { columns, load } from './index'
import Breadcrumb from '@/views/resource/components/resource/breadcrumb.vue'

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 侦听过滤器
watch(() => filter?.repository, () => {
  breadcrumb.value.setHome()
  refresh(true)
})

const props = defineProps({
  selectedIds: Array
})

// 当前目录ID
const path = ref()
watch(path, () => refresh(true))

// 加载数据
const loadData = (params) => {
  params = params || {}
  filter?.keyword && (params.search = filter.keyword)
  path.value && (params.folderId = path.value)
  return load(filter.repository, params, props?.selectedIds)
}

// 面包屑
const breadcrumb = ref(null)

// 点击面包屑的文件夹
const clickBreadcrumb = (e) => {
  path.value = e?.id
}

// 点击全部文件返回根目录
const clickHome = (lib) => {
  path.value = null
}

// 点击表格中的文件
const openFolder = (file) => {
  path.value = file.id
  breadcrumb.value.openPath(file)
}

defineExpose({
  validate: () => {
    if (selected.value?.length) {
      return selected.value.map(e => e.id)
    }
    
    MessagePlugin.info('请选择资源')
    throw undefined
  }
})
</script>

<template>
  <s-page id="course-resource" tight>
    <template #aside>
      <!-- 左侧资源库 -->
      <s-category v-model:active="filter.repository" type="repository" auto-select-first title="素材库" width="180px" />
    </template>

    <template #more>
      <!-- 文件路径 -->
      <breadcrumb ref="breadcrumb" @home="clickHome" @path="clickBreadcrumb" />
    </template>

    <s-table
      v-if="filter.repository"
      ref="mtable"
      row-key="rowKey"
      :api="loadData"
      :columns="columns"
      :default-sort="{ field: 'updateTime' }"
      v-model:selected="selected"
      container="#course-resource"
      async-loading
    >
      <template #keyword="{ row, rowIndex }">
        <t-space v-if="row?.itemType == 'folder'">
          <a class="name" @click="openFolder(row)">
            <PhFolderSimple weight="fill" class="ticon" />
            <span>{{ row.name }}</span>
          </a>
        </t-space>
        <span v-else>{{ row.name }}</span>
      </template>
    </s-table>
  </s-page>
</template>

<style lang="less" scoped>
.s-page {
  height: 60vh;
  border: 1px solid var(--td-gray-color-3);
  border-radius: 12px;
  overflow: hidden;
  .t-table :deep(.t-table__header) {
    border-top-right-radius: 12px;
  }

  .t-breadcrumb {
    margin-bottom: 0;
    // padding: 8px 16px;
    
    padding: var(--td-comp-paddingTB-s) var(--td-comp-paddingLR-l);
    background: var(--td-brand-color-1);
  }

  .name {
    display: flex;
    align-items: center;
    gap: 4px;
  }

  // :deep(.t-list__inner) {
  //   padding: 0 var(--td-comp-paddingLR-l)
  // }
  // .t-list-item {
  //   padding: 6px 24px;
  //   background: var(--td-gray-color-1);
  //   +.t-list-item { margin-top: 12px }
  // }
}
</style>
