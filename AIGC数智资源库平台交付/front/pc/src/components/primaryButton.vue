<template>
  <a-button type="primary" class="primary-button">
    <template #icon><slot name="icon" /></template>
    <slot />
  </a-button>
</template>

<style lang="less" scoped>
.primary-button {
  background: linear-gradient(270deg, #6846E5 0%, #4F46E5 100%);
}
</style>
