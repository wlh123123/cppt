<script setup>
const props = defineProps({ status: [String, Number]})

const statuses = [
  { label: '未开始', theme: 'default' }, //F59E0B
  { label: '进行中', theme: 'success' },
  { label: '已结束', theme: 'default' },
]

const status = computed(() => {
  const i = +props.status
  return props.status ? statuses[+props.status] : null
})
</script>

<template>
  <uni-tag v-if="status" :type="status.theme" :text="status.label" circle></uni-tag>
</template>
