<script setup>
import { PhPlus } from '@phosphor-icons/vue'
import { useTable } from '@/composables'
import { columns, popupColumns, options, minOptions, types } from './constants'
import useQuestion from './index'

// 引用详情
import ReferenceView from './components/reference.vue'

const props = defineProps({
  popup: Boolean, // 是否弹窗
  random: Boolean, // 是否随机抽题
  canChooseMaterial: Boolean, // 是否可以选材料题
})

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 使用组件功能接口，操作成功更新表格
const api = useQuestion(() => refresh())

// 选中分类
const categoryId = ref()
watch(categoryId, () => refresh(true))

// 数据接口
const loadData = params => {
  params = params || {}
  filter.keyword && (params.keyword = filter.keyword)
  categoryId.value && (params.categoryId = categoryId.value)
  return api.load(params)
}

// 抽题统计
const counts = ref()
counts.value = Object.fromEntries(Object.keys(types).map(e => [e, 0]))
// 实时统计分组题目数量
const statistics = ref(true)
// 随机抽题 - 选择分类后统计各种题型
if (props.random) {
  watch(categoryId, () => {
    api.random({ categoryIds: [categoryId.value] }, true).then(data => {
      statistics.value = data
    })
  }, { immediate: true })
}

// 选中的有没有被引用的题目，有则不能批量删除
const isReference = computed(() => selected.value?.find(e => e.referenceCount > 0))


// ---- 以下是固定表达，无需更改
const validate = () => {
  if (props.random) {
    return api.random({ categoryIds: [categoryId.value], questionCounts: counts.value })
  } else {
    if (!selected.value.length) throw undefined
    return selected.value
  }
}
defineExpose({ validate })
</script>

<template>
  <!-- 弹窗界面：选题或随机抽题 -->
  <s-page v-if="popup" id="question-picker" tight class="popup">
    <template #aside>
      <s-category v-model:active="categoryId" type="question" title="习题分组" :all-title="random ? null : '全部习题'" />
    </template>
    
    <div v-if="random" class="statistics">
      <h4>抽题数量</h4>
      <template v-if="statistics.length">
        <div v-for="item in statistics" class="statistic">
          <h4>{{ types[item.questionType].label }}</h4>
          <t-space align="center">
            <span>共 {{ item.count }} 道</span>
            <t-input-number v-model="counts[item.questionType]" label="抽" suffix="道" :min="0" :max="item.count" :allow-input-over-limit="false" theme="normal" size="small" align="center" auto-width placeholder="" />
          </t-space>
        </div>
      </template>
      <div v-else-if="categoryId" class="random-empty">当前分组没有题目</div>
      <div v-else class="random-empty">请先选择需要抽题的习题分组</div>
    </div>
    <s-table
      v-else
      ref="mtable"
      container="#question-picker"
      :api="loadData"
      :columns="popupColumns(canChooseMaterial)"
      :default-sort="{ field: 'updateTime' }"
      v-model:selected="selected"
      async-loading
    >
    </s-table>
  </s-page>

  <!-- 正常页面 -->
  <s-page v-else title="习题库" borderless>
    <!-- 快捷操作 -->
    <template #quick>
      <t-button theme="primary" @click="api.add(categoryId)">
        <template #icon><ph-plus weight="bold" class="t-icon" /></template>
        <span>新建题目</span>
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
        <s-button v-if="!isReference" label="批量删除" icon="ph-trash-simple" danger @click="api.remove(selected)" />
      </s-page-batch-bar>
    </template>
    
    <!-- 搜索框 -->
    <template #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @change="() => refresh()" />
    </template>

    <template #aside>
      <s-category v-model:active="categoryId" type="question" title="习题" type-name="分组" all-title="全部习题" :editable="$hasRole('admin')" />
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
          <!-- <s-button icon-tip="预览" icon="ph-eye" size="small" @click="api.preview(row)" /> -->
          <s-button icon-tip="编辑" icon="ph-pencil-simple-line" size="small" @click="api.edit(row)" />
          <t-dropdown :options="row?.referenceCount ? minOptions : options" :max-column-width="200" trigger="click" @click="(e) => api[e.value](row)">
            <s-button icon-tip="更多" icon="ph-dots-three" size="small" />
          </t-dropdown>
        </s-cell-title>
      </template>
      <template #reference="{ row }">
        <reference-view :question="row" />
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

  .statistics {
    padding: 12px 12px;

    .statistic {
      display: flex;
      align-items: center;
      justify-content: space-between;

      margin-top: 8px;
      padding: 8px 12px;
      border-radius: 6px;
      color: var(--td-text-color-primary);
      background: var(--td-gray-color-2);
    }
  }
  .random-empty {
    padding: 12px 0;
    color: var(--td-gray-color-5)
  }
}
</style>
