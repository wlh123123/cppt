<script setup>
import { useSettingStore } from '@/store'
import { useTable } from '@/composables'
import { columns } from './constants'
import { loadResource, loadCatalogs } from './index'
import useResource from '../index'
import Catalog from './components/catalog.vue'

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 下载和预览文件的方法
const { preview, download } = useResource()

// 页面标签
const tabs = [{label: '综合检索', value: 0}, /*{label: 'AI检索', value: 1}*/]
// 当前选中标签
const tab = ref(0)

// 数据接口
const loadData = (params) => {
  params = params || {}
  filter.keyword && (params.keyword = filter.keyword)
  if (labels.value?.length) {
    params.tagIds = labels.value
  }
  if (catalogs.value?.length) {
    params.catalogs = catalogs.value
  }
  return loadResource(params).then(e => {
    return e
  })
}

// 编目和标签两个变量
const catalogs = ref()
const labels = ref()

// 标签过滤
const isLabelSearch = ref(false)
const labelKey = ref()
const filterLabel = computed(() => {
  if (labelKey.value) {
    return (node) => {
      return !node.label.indexOf(labelKey.value)
    }
  }
  return null
})

// 条件自动搜索
watch([catalogs, labels], () => {
  refresh()
})

// 搜索类型
const channel = ref('resource')

// // 不显示次级菜单
// onBeforeMount(() => {
//   useSettingStore().sider = false
// })
// onUnmounted(() => {
//   useSettingStore().sider = true
// })
</script>

<template>
  <s-page title="综合检索" tight borderless>
    <template #header>
      <!-- <s-page-header v-model="tab" :tabs="tabs" @change="() => refresh()" /> -->

      <div class="search">
        <s-page-search v-model="filter.keyword" size="large" placeholder="请输入关键词搜索" @change="() => refresh()" />
      </div>
    </template>

    <template #aside>
      <s-page-sider style="width:200px">
        <!-- 编目树 -->
        <catalog v-model="catalogs" class="catalog-body" />
      </s-page-sider>
    </template>

    <template #aside-right>
      <s-category v-model="labels" title="标签" type="label" width="240px" checkable />
    </template>

    <!-- 批量操作 -->
    <!-- <template #batch v-if="tab == 0 && selected?.length">
      <s-page-batch-bar :total="selected.length">
        <s-button label="批量下载" icon="ph-download-simple" @click="Api.download(selected)" />
        <s-button label="批量删除" icon="ph-trash" @click="Api.remove(selected)" />
      </s-page-batch-bar>
    </template> -->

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
        <s-cell-title :title="row.name" @click="preview(row)"></s-cell-title>
      </template>
    </s-table>
  </s-page>
</template>

<style lang="less" scoped>
.catalog-body, .label-body {
  // padding: var(--td-comp-paddingTB-m) 0;
}
.label-header {
  // margin-top: var(--td-comp-margin-m);
  display: flex;
  align-items: center;
  justify-content: space-between;

  border-radius: 6px;
  padding: 6px 8px;
  background: var(--td-gray-color-2);

  &-title {
    flex: 1;
    font-weight: 500;
    :deep(.t-badge--circle) {
      background-color: var(--td-brand-color);
    }
  }
  .t-input__wrap {
    :deep(.t-input) {
      background: none !important;
      border: 0 !important;
      padding: 0 !important;
      height: auto !important;
      border-radius: 0 !important;
      box-shadow: none !important;
    }
  }
}
.search {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 30px 20%;
  :deep(.t-input__wrap) {
    width: 100% !important;
  }
  :deep(.t-input) {
    // box-shadow: none !important;
  }
  :deep(.t-select__wrap), :deep(.t-select) {
    height: 100%;
  }
  background: linear-gradient(270.22deg, rgba(79, 70, 229, 0.8) -0.06%, rgba(66, 56, 226, 0.4) 98.13%),
radial-gradient(92.26% 92.26% at 50% 37.64%, rgba(239, 231, 255, 0.3) 0%, rgba(229, 244, 255, 0.3) 100%) /* warning: gradient uses a rotation that is not supported by CSS and may not behave as expected */;
}
</style>
