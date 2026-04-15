<script setup>
defineProps({ title: String })
</script>

<template>
  <div class="dashboard-card">
    <h3 v-if="title" class="dashboard-card-header">{{ title }}</h3>

    <slot />
  </div>
</template>

<style lang="less" scoped>
.dashboard-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 20px;
  margin-bottom: 16px;
  border-radius: 16px;
  background: var(--td-bg-color-container);
  &-header {
    display: flex;
    align-items: center;
    padding-bottom: 20px;
    &-content { flex: 1; }
  }
}
</style>
