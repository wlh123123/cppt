<script setup>
import { useEventBus } from '@vueuse/core'
import { useUploadStore } from '@/store'
import { useTable, useFileDialog, useDropZone } from '@/composables'
import { columns, useMenuOptions } from './constants'
import useResource from '../index'

// 顶部资源库和面包屑
import Repository from '../components/repository/index.vue'
import Breadcrumb from '../components/resource/breadcrumb.vue'

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 使用组件功能接口，操作成功更新表格
const api = useResource(() => refresh())

// 当前知识库
const repository = ref()
// 当前目录ID
const path = ref()

// 数据接口
const loadData = params => {
  params = params || {}
  params.folderId = path.value
  filter.keyword && (params.keyword = filter.keyword)
  return repository.value?.id ? api.load(repository.value.id, params) : Promise.resolve(null)
}

// 监视重新加载
watch([path, repository], ([n1,n2], [o1,o2]) => {
  if (n1 != o1 || n2 != o2) {
    filter.keyword = null
    refresh(true)
  }
})

// 使用上传公共组件
const { appendFiles } = useUploadStore()
// 选择文件回调
const onDrop = async (files) => {
  const params = { libraryId: repository.value.id, businessType: 'resource'}
  path.value && (params.folderId = path.value)
  await appendFiles(files, params)
}
// 手动上传
const { open: openFileDialog } = useFileDialog({ onDrop })
// 拖拽上传：表格区域作为上传区域
const { isOverDropZone } = useDropZone('dropZone', { onDrop })

// 更多操作的下拉框选项
const options = useMenuOptions()

// 面包屑
const breadcrumb = ref(null)

// 点击全部文件返回根目录
const clickHome = () => {
  path.value = null
}

// 点击面包屑的文件夹
const clickBreadcrumb = (e) => {
  if (path.value == e?.id) {
    refresh()
  } else {
    path.value = e?.id
  }
}

// 点击表格中的文件，进入文件夹或打开文件
const clickFile = (file) => {
  if (file?.type) {
    api.preview(file)
  } else {
    path.value = file.id
    breadcrumb.value.openPath(file)
  }
}

// 选中文件夹需要隐藏批量操作
const hasSelectFolder = computed(() => {
  return selected.value.find(e => !e?.type)
})
// 选中未审核/已拒绝的需要隐藏批量操作
const hasSelectUnAudit = computed(() => {
  return selected.value.find(e => e?.audit_status != 1)
})
// 当选中未审核/已拒绝更多批量操作需要隐藏“归档”菜单
const batchOptions = computed(() => {
  return hasSelectUnAudit.value ? (options.batch.filter(e => e.value != 'archive')) : options.batch
})

// 监听上传结果，然后刷新页面
const eBus = useEventBus('uploader')
eBus.on(e => (e == 'ok' && refresh()))
</script>

<template>
  <s-page>
    <template #header>
      <Repository v-model="repository" @change="breadcrumb.setHome()" />
    </template>

    <!-- 快捷操作 -->
    <template v-if="repository" #quick>
      <t-space :size="12" class="page-actions">
        <t-button theme="primary" variant="base" @click="openFileDialog()">
          <span>上传文件</span>
          <template #suffix><ph-monitor-arrow-up class="t-icon" /></template>
        </t-button>
        <t-button theme="primary" variant="outline" @click="() => api.newFolder(path, repository)">
          <template #icon><ph-folder-plus weight="bold" class="t-icon" /></template>
          <span>新建文件夹</span>
        </t-button>
      </t-space>
    </template>

    <!-- 批量操作 -->
    <template v-if="repository" #batch>
      <s-page-batch-bar v-if="selected?.length" :total="selected.length">
        <!-- 选中文件夹不能批量操作 -->
        <template v-if="!hasSelectFolder">
          <!-- 未审核或已拒绝不能收藏 -->
          <s-button v-if="!hasSelectUnAudit" label="批量收藏" icon="ph-star" show-loading :click="() => api.favorite(selected)" />
          <s-button label="批量下载" icon="ph-download-simple" :click="() => api.download(selected)" show-loading />
        </template>

        <s-button label="批量移动" icon="ph-arrow-u-up-right" @click="api.move(selected, repository)" />
        <s-button label="批量复制" icon="ph-copy-simple" @click="api.copy(selected, repository)" />

        <!-- 选中文件夹不能批量操作 -->
        <t-dropdown v-if="!hasSelectFolder" :options="batchOptions" :min-column-width="150" trigger="click" @click="(e) => api[e.value](selected, repository)">
          <t-button theme="primary" variant="text" shape="round">
            <template #suffix><ph-caret-down class="t-icon" /></template>
            <span>更多</span>
          </t-button>
        </t-dropdown>
        <s-button v-else label="批量删除" icon="ph-trash-simple" danger @click="api.remove(selected, repository)" />
      </s-page-batch-bar>
    </template>

    <!-- 搜索框 -->
    <template #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @change="() => refresh()" />
    </template>

    <!-- 面包屑：路径 -->
    <template #more>
      <Breadcrumb ref="breadcrumb" :repository="repository" @home="clickHome" @path="clickBreadcrumb" />
    </template>

    <div ref="dropZone" :hidden="!repository" :class="{isOverDropZone}">
      <s-table
        ref="mtable"
        row-key="rowKey"
        :api="loadData"
        :columns="columns"
        :default-sort="{ field: 'updateTime' }"
        v-model:selected="selected"
        keep-alive
      >
        <!-- 文件名 -->
        <template #name="{ row }">
          <s-cell-title :title="row.name" @click="clickFile(row)">
            <template #title-extra>
              <t-tag v-if="row.auditStatus == 0" variant="light" size="small">待审批</t-tag>
              <t-tag v-else-if="row.auditStatus == 2" theme="warning" variant="light" size="small">已拒绝</t-tag>
              <t-tag v-else-if="row.auditStatus == 3" theme="warning" variant="light" size="small">处理中</t-tag>
            </template>
            <template v-if="!row?.type" #icon><ph-folder-simple weight="fill" /></template>
            <!-- 大文件处理中不能操作 -->
            <template v-if="row.auditStatus != 3">
              <template v-if="row?.type">
                <s-button v-if="row?.isFavorite == 1" icon-tip="取消收藏" icon="ph-star" icon-weight="fill" icon-color="var(--td-warning-color-6)" size="small" :click="() => api.unfavorite(row)" />
                <s-button v-else icon-tip="收藏" icon="ph-star" size="small" :click="() => api.favorite(row)" />
                <!-- @todo 下载可能需要DoubleCheck -->
                <s-button icon-tip="下载" icon="ph-download-simple" size="small" :click="() => api.download(row)" show-loading />
              </template>
              <t-dropdown :options="row?.type ? options.more : options.folder" :min-column-width="150" trigger="click" @click="(e) => api[e.value](row, repository)">
                <s-button icon-tip="更多" icon="ph-dots-three" size="small" />
              </t-dropdown>
            </template>
          </s-cell-title>
        </template>
      </s-table>
    </div>
  </s-page>
</template>

<style lang="less" scoped>
.t-breadcrumb {
  padding: var(--td-comp-paddingTB-l) var(--td-comp-paddingLR-l) 0;
}
.isOverDropZone {
  // background: #F00;
  border-radius: 12px;
  border: 2px dashed var(--td-brand-color-7);
  overflow: hidden;
}
</style>
