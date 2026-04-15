<script setup>
import { useTable } from '@/composables'
import useRepository from '../repository'
import useResource from '../../index'

// 表格参数，{refresh:刷新表格}
const { refresh } = useTable()

import { PhFolderSimple, PhHardDrives } from '@phosphor-icons/vue'
import Breadcrumb from './breadcrumb.vue'

const props = defineProps({
  repository: Object,
  // path: String
})

// 全部资源库列表
const repository = ref(props.repository)
// 当前加载目录ID
const path = ref(null)

// 监视重新加载
watch(path, () => refresh())
watch(repository, (n,o) => (n?.id!=o?.id && refresh()))

// 加载数据
const loadData = () => {
  if (repository.value) {
    const params = {
      folderId: path.value?.id,
      itemType: 'folder'
    }
    return useResource().load(repository.value.id, params)
  } else {
    return useRepository().load()
  }
}

// 面包屑
const breadcrumb = ref(null)

// 点击全部文件返回根目录
const clickHome = (lib) => {
  repository.value = lib
  path.value = null
}

// 点击面包屑的文件夹
const clickBreadcrumb = (e) => {
  path.value = e
}

// 点击表格中的文件
const clickFile = (file) => {
  if (!repository.value) {
    repository.value = file
  } else if (!file?.type) {
    path.value = file
    breadcrumb.value.openPath(file)
  }
}

// 表格列表
const columns = [
  { colKey: 'name', title: '文件名', ellipsis: true }
]

// ---- 以下是固定表达，无需更改
const validate = async () => {
  if (!repository.value) throw undefined
  return {
    repositoryId: repository.value?.id,
    pathId: path.value?.id,
    target: path.value?.id ? path.value.name : repository.name
  }
}
defineExpose({ validate })
</script>

<template>
  <div class="resource-folder">
    <!-- 文件路径 -->
    <breadcrumb ref="breadcrumb" :repository="repository" @home="clickHome" @path="clickBreadcrumb" show-home />

    <!-- 文件列表 -->
    <s-table
      ref="mtable"
      :api="loadData"
      :columns="columns"
      :show-header="false"
      :fixed-header="false"
      empty="选择当前路径"
      disable-data-page
    >
      <template #name="{ row, rowIndex }">
        <a class="name" @click="clickFile(row)">
          <component :is="repository ? PhFolderSimple : PhHardDrives" weight="fill" />
          <span>{{ row.name }}</span>
        </a>
      </template>
    </s-table>
  </div>
</template>

<style lang="less" scoped>
.resource-folder {
  .t-breadcrumb {
    padding: var(--td-comp-paddingTB-s) var(--td-comp-paddingLR-l);
    background: var(--td-brand-color-1);
  }
  .name {
    display: flex;
    align-items: center;
    gap: 4px;
  }
  .t-table {
    :deep(.t-table__row--selected td) {
      color: var(--td-brand-color);
      font-weight: 600 !important;
    }
  }
}
</style>