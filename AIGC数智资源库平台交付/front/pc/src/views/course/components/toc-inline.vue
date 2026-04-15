<script setup>
const model = defineModel()

// 组件属性
const props = defineProps({
  toc: Object,
  data: { type: Array, default: () => [] },
})

// 两种数据格式
const tree = computed(() => props.toc?.tree || null)
const list = computed(() => props.toc?.map || null)
const last = computed(() => list.value[categoryId.value[categoryId.value.length - 1]] ?? null)

// 分类列表，组件是多选，这里用来生成单选的
const categoryId = ref([])
watch([model, list], ([cateId]) => {
  if (cateId && list.value) {
    categoryId.value = []
    generateCategoryId(cateId)
  }
})

// 逐级往上查找父分类
const generateCategoryId = (cateId) => {
  if (list.value?.hasOwnProperty(cateId)) {
    categoryId.value.unshift(cateId)
    generateCategoryId(list.value[cateId]?.parentId)
  }
}
</script>

<template>
  <a-cascader
    v-model:value="categoryId"
    :options="tree"
    :field-names="{ label: 'name', value: 'id' }"
    :allow-clear="false"
    :bordered="false"
    change-on-select
    class="cascader"
    @change="model = categoryId[categoryId.length-1]">
    <template #suffixIcon></template>
    <template #expandIcon><ph-caret-right weight="bold" class="anticon" /></template>
    <template #displayRender="{ labels }">
      <!-- {{ selectedOptions }} -->
      <a-space :size="4" align="center" class="course-top-line">
        <span>课件</span>
        <a-space v-for="(label,index) in labels" :size="6" align="center">
          <span>{{ label }}</span>
          <a-tag v-if="list[categoryId[index]]?.resources?.length" :bordered="false" color="green">
            {{list[categoryId[index]].resources.length}}篇
          </a-tag>
          <a-tag v-else-if="index == labels.length - 1" :bordered="false" color="default">暂无课件</a-tag>
          <ph-caret-down v-if="index == labels.length - 1" weight="bold" class="anticon" />
        </a-space>
        <template #split>
          <a-typography-text disabled><small>/</small></a-typography-text>
        </template>
      </a-space>
    </template>
  </a-cascader>
</template>

<style lang="less" scoped>
.cascader {
  &.ant-cascader {
    width: auto;
  }
  .ant-tag {
    margin-right: 0;
  }
  :deep(.ant-select-selector) {
    padding: 0;
  }
}
</style>

