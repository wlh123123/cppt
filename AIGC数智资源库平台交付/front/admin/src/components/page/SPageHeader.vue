<script setup>

// <tabs>的model
const model = defineModel()
// 左上角搜索框
const keyword = defineModel('keyword')
const emit = defineEmits(['search'])

const props = defineProps({
  // 透传给<tabs>组件的数据
  tabs: { type: Array, required: true },

  // 左上角是否显示搜索框
  showSearch: Boolean,
})

// 定义Model并设置默认选中第一个
model.value = props.tabs[0]?.value

</script>

<template>
  <t-tabs v-model="model" :list="tabs" scroll-position="auto">
    <!-- 选项卡右侧的操作区域 -->
    <template v-if="showSearch || $slots.action" #action>
      <slot name="action" />
      <s-page-search v-if="showSearch" v-model="keyword" placeholder="请输入关键词搜索" @change="emit('search', keyword)" />
    </template>
  </t-tabs>
</template>

<style lang="less" scoped>
.t-tabs :deep {
  &(.t-tabs__nav-container) {
    padding-left: var(--td-comp-paddingLR-m);
  }
  
  &(.t-tabs__operations--right) {
    display: flex;
    align-items: center;
    margin-right: var(--td-comp-margin-s);
    height: var(--td-comp-size-xxl);
    line-height: var(--td-comp-size-xxl);
  }
}
</style>
