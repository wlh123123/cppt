<script setup>
const model = defineModel()

// 拖拽排序
const onDragSort = ({ currentIndex, targetIndex }) => {
  const temp = model.value[currentIndex]
  model.value[currentIndex] = model.value[targetIndex]
  model.value[targetIndex] = temp
}
</script>

<template>
  <t-tagInput v-model="model" drag-sort @drag-sort="onDragSort" />
</template>
