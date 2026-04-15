<script setup>
import { PhCaretRight, PhCaretDown, PhFunnel, PhMagnifyingGlass } from '@phosphor-icons/vue'

const emit = defineEmits(['DragSort'])

const loading = defineModel('loading')
// 表格数据
const data = defineModel('data', { type: Array, default: [] })
// const data = defineModel('data', { type: Array })
// 批量操作选中ID列表
const selectedId = defineModel('selectedId', { type: Array, default: [] })
// 批量操作选中对象数组
const selected = defineModel('selected', { type: Array, default: [] })
// 筛选条件
const filter = defineModel('filter', { type: Array, default: [] })
// 表格排序
const sorter = defineModel('sorter')

// 批量操作选中ID变化时同步更新对象
watch([selectedId, data], () => {
  selected.value = data.value?.filter(e => selectedId.value.includes(e[props.rowKey]))
})

const props = defineProps({
  container: { type: String, default: '#s-page-content' },
  // 唯一字段
  rowKey: { type: String, default: 'id' },
  // 接口实例
  api: Function,
  // 树状结构
  isTree: Boolean,
  // 每页记录数
  pageSize: {
    type: Number,
    default: 20
  },
  // 分页模式：加载更多
  asyncLoading: Boolean,
  // 树形结构的行选中（多选），父子行选中是否独立 
  checkStrictly: Boolean,
  // 是否在点击行时展开树形结构节点
  expandTreeNodeOnClick: Boolean,
  // 禁止分页
  disableDataPage: Boolean,
  // 不要行分割线
  borderless: Boolean,
  // 是否允许多重排序，目前只支持单个排序
  multipleSort: Boolean,
  // 是否展开全部
  expandAll: Boolean,
  // 是否需要固定表格头
  fixedHeader: { type: Boolean, default: true },
  // 每次都刷新？
  keepAlive: Boolean,
  // 默认排序字段
  defaultSort: Object,
})

// 总记录数
const total = ref(0)
const showPageControl = computed(() => total.value > props.pageSize)
const hasMore = computed(() => {
  if (props.asyncLoading && !loading.value && total.value > currentPage.value * props.pageSize) {
      return 'load-more'
  }
  return ''
})

// 表格分页配置
const currentPage = ref(1)
const pagination = computed(() => (props.disableDataPage ? null : {
  current: currentPage.value, // 当前页码
  total: total.value, // 总记录数，为0时不显示
  pageSize: props.pageSize, // 每页默认记录数
  showPageSize: false, // 不允许选择分页数量
  showPageNumber: showPageControl.value, // 当记录数大于分页记录数时才显示
  showPreviousAndNextBtn: showPageControl.value, // 当记录数大于分页记录数时才显示
  size: 'small', // 小型样式
}))

// 重载数据
const reload = (force = false) => {
  // 清空已选择
  selectedId.value = []
  selected.value = []
  if (force) {
    filter.value = []
    sorter.value = []
  }
  // 重新加载第一页
  loadData(force ? 1 : currentPage.value, force)
}
// 点击页码时加载分页数据
const onPageChange = ({ current }) => loadData(current)
// 加载数据
const loadData = (page, force) => {
  currentPage.value = page
  if (props.api) {
    loading.value = true
    const params = { ...filter.value }
    if (!props.disableDataPage) {
      // @TODO 传pageSize是兼容资源管理的接口，需要统一为size
      Object.assign(params, { page, size: props.pageSize, pageSize: props.pageSize })
    }
    // 单个排序
    if (!props.multipleSort && sorter.value?.sortBy) {
      params.sortField = sorter.value.sortBy
      // 表格排序属性 sort 的值为 { sortBy: 'date', descending: true }，其中 descending 表示是否为降序排序，值为 true 表示降序，值为 false 表示升序
      // 接口参数：0 = 升序ASC，1 = 降序DESC
      params.sortOrder = +sorter.value.descending
    } else if (props.defaultSort) {
      // 表格默认排序
      params.sortField = props.defaultSort.field
      params.sortOrder = props.defaultSort?.value ?? 1
    }
    // 开始请求数据
    props.api(params, force).then(e => {
      // 暂时兼容
      const rows = e?.items || e?.rows
      if (rows) {
        total.value = e?.total || 0
        currentPage.value = +(e?.page || 1)

        if (props.asyncLoading && currentPage.value > 1) {
          // 加载更多需要拼凑列表
          data.value = data.value.concat(rows || [])
        } else {
          // 分页模式只显示最后一次列表
          data.value = rows || []
        }
      } else {
        // 数据未分页
        data.value = e || []
      }
    }).finally(() => {
      loading.value = false
    })
  }
}
// 接口变化时需要重新加载
watch(() => props.api, () => reload(true))

// 树状结构
const treeConfig = reactive({
  childrenKey: 'child',
  treeNodeColumnIndex: 0,
  indent: 24,
  checkStrictly: props.checkStrictly,
  expandTreeNodeOnClick: props.expandTreeNodeOnClick,
})

// 树状结构保留已展开的节点
const expandedNodes = ref([])
const setExpandedTreeNodes = (e) => {
  expandedNodes.value = e
}
// 树状结构展开/关闭图标
const treeExpandAndFoldIconRender = (h, { type, row }) => {
  return h(type === 'expand' ? PhCaretRight : PhCaretDown, {weight: 'fill', style: {fontSize: '.75em'}})
}

// 拖拽后保存新的顺序
const onDragSort = ({ newData, data, currentData }) => {
  data.value = newData
  emit('DragSort', newData)
}

// 切换排序
const onSortChange = (value) => {
  sorter.value = value
  reload()
}

// 条件筛选
const onFilterChange = (value) => {
  filter.value = value
  reload()
}

// 收展全部
const mtable = ref(null)
watch(() => props.expandAll, (e) => {
  e ? mtable.value?.expandAll() : mtable.value?.foldAll()
})

// 需要暴露的变量
defineExpose({ data, selectedId, selected, filter, sorter, reload })

// 立即加载数据
onMounted(() => {
  props.keepAlive || reload()
})
// 激活时刷新数据
onActivated(() => {
  if (props.keepAlive && !loading.value) {
    reload()
  }
})
</script>

<template>
  <!-- 树状必须使用enhanced -->
  <!-- 
    table-layout="auto"
    horizontal-scroll-affixed-bottom
    pagination-affixed-bottom
    :lazy-load="asyncLoading"
    header-affixed-top="{ container: 's-page-container' }" -->
  <t-enhanced-table
    ref="mtable"
    :row-key="rowKey"
    :data="data"
    cell-empty-content="-"
    hover
    :header-affixed-top="fixedHeader ? { container } : false"
    :horizontal-scroll-affixed-bottom="fixedHeader ? { container } : false"

    :multiple-sort="multipleSort"
    :sort="sorter"
    @sort-change="onSortChange"
    hide-sort-tips
    show-sort-column-bg-color

    :filter-value="filter"
    :filter-row="() => {}"
    @filter-change="onFilterChange"

    :defaultActiveRowKeys="selectedId"
    v-model:selectedRowKeys="selectedId"
    row-selection-allow-uncheck

    :tree="isTree ? treeConfig : {}"
    :tree-expand-and-fold-icon="treeExpandAndFoldIconRender"
    :expanded-tree-nodes="expandedNodes"
    @expanded-tree-nodes-change="setExpandedTreeNodes"

    :pagination="(!asyncLoading && pagination?.total) ? pagination : null"
    @page-change="onPageChange"

    @drag-sort="onDragSort"

    :loading="loading"
    :async-loading="hasMore"
    @async-loading-click="onPageChange({ current: pagination.current + 1})"

    :class="{ borderless }"
    class="table"
  >
    <!-- 筛选图标 -->
    <template #filterIcon="{ col }">
      <PhMagnifyingGlass v-if="col.colKey == 'keyword'" />
      <PhFunnel v-else />
    </template>
    <!-- 排序图标 -->
    <template #sortIcon="{ col }">
      <PhCaretDown weight="fill" style="font-size: .75em;" />
    </template>
    <!-- 展开图标 -->
    <!-- <template #expandIcon="{ type }">
      <component :is="type === 'expand' ? PhCaretRight : PhCaretDown" weight="fill" style="font-size: .75em;" />
    </template> -->

    <!-- 动态透传所有插槽 -->
    <template v-for="(_, name) in $slots" #[name]="slotData">
      <slot :name="name" v-bind="slotData || {}"></slot>
    </template>
  </t-enhanced-table>
</template>

<style lang="less" scoped>
.table {
  // display: block;
  &.borderless {
    :deep(th), :deep(td) {
      border-bottom: 0 !important;
    }
  }
  :deep(.t-table__affixed-header-elm-wrap) {
    height: 48px !important;
  }
  :deep(.t-table__affixed-header-elm-wrap .scrollbar::-webkit-scrollbar) {
    display: none;
  }
}
</style>
