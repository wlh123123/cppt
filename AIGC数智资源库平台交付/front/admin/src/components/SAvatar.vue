<script setup>
const props = defineProps({
  name: String,
  avatar: String,
  icon: [String, Object],
  user: Object,
  size: { type: String, default: '32px' },
  shape: { type: String, default: 'circle' }
})

const name = props.name || props.user?.userName || ''
const avatar = props.avatar || props.user?.avatar || ''
</script>

<template>
  <!-- 头像 -->
  <t-avatar v-if="avatar" :image="ravatar" :size="size" :shape="shape" />
  <!-- 图标 -->
  <t-avatar v-else-if="icon" :size="size" :shape="shape">
    <template #icon><component :is="icon" /></template>
  </t-avatar>
  <!-- 没有头像用名字 -->
  <t-avatar v-else :size="size" :shape="shape">{{ name }}</t-avatar>
</template>

<style scoped>
.t-avatar {
  background: var(--td-bg-color-component) !important;
  color: var(--td-text-color-primary) !important;
}
</style>