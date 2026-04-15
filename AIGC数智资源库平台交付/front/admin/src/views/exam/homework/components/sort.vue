<script setup>
import { useSortable } from '@vueuse/integrations/useSortable'
import { QuestionTypes } from '@/types/question'

// 排序结果
const sort = toRef(QuestionTypes)

// 拖拽排序
const dragging = ref(false)
const sortable = useTemplateRef('sortable')
setTimeout(() => {
  useSortable(sortable, sort.value)
}, 200)

// ---- 以下是固定表达，无需更改
defineExpose({ validate: () => sort.value })
</script>

<template>
  <s-page tight borderless>
    <t-space :size="4" align="center" class="title">
      <s-text theme="error" strong>拖拽排序</s-text>
      <span>确认将按列表顺序自动排序作业的所有题目</span>
    </t-space>
    <div ref="sortable" class="sortable">
      <div v-for="(item, index) in sort" class="sortable-item">
        <h4>{{ index+1 }}. {{ item.label }}</h4>
      </div>
    </div>
  </s-page>
</template>

<style lang="less" scoped>
.s-page {
  .title {
    font: var(--td-font-body-small);
  }

  .sortable {
    &-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      cursor: move;

      margin-top: 8px;
      padding: 8px 12px;
      border-radius: 6px;
      color: var(--td-text-color-primary);
      background: var(--td-gray-color-2);
    }
  }
}
</style>
