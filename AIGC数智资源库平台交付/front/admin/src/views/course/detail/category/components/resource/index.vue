<script setup>
import { useTable } from '@/composables'
import { columns } from './constants'
import useResource from './index'

// 当前课程的指定目录
const courseId = inject('courseId')
const categoryId = inject('categoryId')
const knowledges = inject('knowledges')
const data = ref()

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 资源操作对象
const resource = computed(() => useResource(courseId, categoryId.value, () => refresh()))

// // 检测变化刷新
// watch(categoryId, () => {
// //   // resource = useResource(courseId, categoryId.value, () => refresh())
//   refresh(true)
// })

// 拖拽排序
const onDragSort = (value) => {
  const relationIds = value.map(e => e.relationId)
  resource.value.sort(relationIds).catch(e => {
    refresh()
  })
}
</script>

<template>
  <div class="card">
    <div class="card-title"><h3>素材</h3></div>
    <div>
      <t-button theme="primary" variant="outline" size="small" @click="resource.add(data?.map(e => e.id))">
        <template #icon><PhPlus weight="bold" class="t-icon" /></template>
        <span>选择素材</span>
      </t-button>
    </div>

    <s-table
      ref="mtable"
      v-model:data="data"
      :api="resource.load"
      :columns="columns"
      :page-size="1e3"
      :default-sort="{ field: 'updateTime' }"
      @drag-sort="onDragSort"
      drag-sort="row-handler"
      container="#course-category"
      async-loading
    >
      <!-- 是否必学 -->
      <template #must="{ row, rowIndex }">
        <t-select v-model="row.isRequired" borderless auto-width @change="data[rowIndex].changed = true">
          <t-option label="必学" :value="1" />
          <t-option label="选学" :value="0" />
        </t-select>
      </template>
      <!-- 关联知识点：暂时未实现 -->
      <template #knowledge="{ row, rowIndex }">
        <t-select v-model="row.knowledgePoint" :options="knowledges" :min-collapsed-num="1" multiple borderless auto-width clearable @change="data[rowIndex].changed = true">
        </t-select>
      </template>
      <template #action="{ row, rowIndex }">
        <t-space :size="0">
          <s-button v-if="data[rowIndex].changed" label="保存" icon2="ph-check-circle" icon-weight="fill" theme="primary" size="small" @click="resource.save(row)" />
          <s-button v-else label="删除" icon2="ph-minus-circle" size="small" danger @click="resource.remove(row)" />
        </t-space>
      </template>
    </s-table>
  </div>
</template>
