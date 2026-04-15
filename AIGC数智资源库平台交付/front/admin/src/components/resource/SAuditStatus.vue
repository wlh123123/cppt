<script setup>
const props = defineProps({
  status: [ Number, String ],
  remark: String
})

// 标签颜色
const themes = {1: 'success', 2: 'danger'}
const theme = computed(() => themes[props.status] || 'default')

// 标签内容
const labels = {1: '通过', 2: '不通过'}
const label = computed(() => labels[props.status] || '待审核')
</script>

<template>
  <t-tag :theme="theme" variant="light-outline" shape="round">{{ label }}</t-tag>
</template>
