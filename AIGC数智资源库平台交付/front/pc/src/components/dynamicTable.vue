<script setup>
// 禁止透传
defineOptions({ inheritAttrs: false })

// models
const model = defineModel()
const filter = defineModel('filter')
const sorter = defineModel('sorter')

// 属性
const props = defineProps({
  type: { type: String, default: 'table' },
  rowKey: { type: String, default: 'id' },
  selection: Boolean,
  load: {
    type: Function,
    default() {
      return null
    }
  },
  // 隐藏分页
  hidePagination: Boolean
})

// 表格相关数据
const data = reactive({
  list: [],
  total: 0,
  size: 20,
})

// 分页数据
const page = ref(1)
const onPageChange = value => {
  page.value = value
}

// 选择状态
const state = reactive({
  fixed: true,
  loading: false,
  selectedRowKeys: computed(() => model.value),
  onChange: selectedRows => model.value = selectedRows
})

// 刷新标识
const reload = ref(0)

// 加载数据
watchEffect(async () => {
  state.loading = true
  try {
    reload.value = reload.value + 1

    const params = { page: page.value, size: data.size, pageSize: data.size }
    if (sorter.value?.order) {
      params.sortField = sorter.value.field
      params.sortOrder = sorter.value.order == 'ascend' ? 0 : 1
    }
    const res = await props.load(Object.assign(params, filter.value))

    if (res.data.hasOwnProperty('total')) {
      // 数据分页
      data.list = res.data?.list || res.data?.items || res.data?.rows || []
      data.total = res.data.total || 0
      data.size = res.data?.pageSize || data.size
    } else {
      // 数据未分页
      data.list = res.data
      data.total = 0
    }
  } catch (error) {
    if (error?.name == 'CanceledError') {
      return false
    }
  }
  state.loading = false
})

const handleChanged = ($, $$, _sorter) => {
  sorter.value = _sorter
}

defineExpose({
  setReload: () => reload.value = 0
})
</script>

<template>
  <flex column class="table-wrapper">
    <a-spin :spinning="state.loading" :delay="100">
    <div class="table">
      <!-- 表格形式 -->
      <a-table
        v-if="type == 'table'"
        v-bind="$attrs"
        :row-key="rowKey"
        :data-source="data.list"
        :pagination="false"
        :show-sorter-tooltip="false"
        :row-selection="selection ? state : null"
        @change="handleChanged">
        <!-- slot透传 -->
        <template v-for="(_, slotName) in $slots" #[slotName]="scope">
          <slot :name="slotName" v-bind="scope ?? {}" />
        </template>
      </a-table>

      <!-- 列表形式 -->
      <template v-else-if="type == 'list'">
        <slot v-if="data.list?.length > 0" :list="data.list" />
        <slot v-else name="empty" />
      </template>
    </div>

    <flex v-if="!hidePagination" align="center" class="pagination select-none">
      <slot name="selection" :selection="state.selectedRowKeys" />
      <flex v-show="data.total > 0" justify="end" align="center" fill>
        <a-pagination
          v-model:current="page"
          :hide-on-single-page="true"
          :show-size-changer="false"
          :page-size="data.size"
          :total="data.total"
          @change="onPageChange" />
        <slot v-if="$slots.total" name="total" :total="data.total"></slot>
        <a-typography-text v-else>共 {{data.total}} 项数据</a-typography-text>
      </flex>
    </flex>

    </a-spin>
  </flex>
</template>

<style lang="less" scoped>
.table-wrapper {
  flex: 1;

  .ant-table-wrapper .ant-table-thead >tr>th {
    background: #FFF !important;
  }
  .table {
    flex: 1;
  }

  .pagination {
    align-self: flex-end;
    margin-top: 24px;
  }
}
</style>