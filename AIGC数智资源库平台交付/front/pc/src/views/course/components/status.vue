<script setup>
const props = defineProps({ status: [String, Number]})

const statuses = [
  { label: '未开始', theme: '#64748B', bordered: false }, //F59E0B
  { label: '进行中', theme: '#22C55E', bordered: null },
  { label: '已结束', theme: '#64748B', bordered: false },
]

const status = computed(() => {
  const i = +props.status
  return props.status ? statuses[+props.status] : null
})
</script>

<template>
  <a-tag v-if="status" :bordered="status.bordered" :color="status.theme">
    {{ status.label }}
  </a-tag>
</template>
