<template>
  <a-layout class="page-content">
    <a-layout-sider v-if="$slots.sider" class="page-content-sider" :width="$attrs?.width ?? 'auto'">
      <slot name="sider" />
    </a-layout-sider>
    <a-layout-content class="page-content-container">
      <slot />
    </a-layout-content>
  </a-layout>
</template>

<style lang="less" scoped>
.page-content {
  flex: 1;
  padding: 24px 0px;
  border-radius: 20px;
  background: white;
  // min-height: 60vh;

  &-sider {
    flex-shrink: 0;
    min-width: 240px !important;
    max-width: 50% !important;
    border-right: 1px solid var(--aigc-border-color);

    padding: 0 16px;
    background: white;
  }

  &-container {
    flex: 1;
    padding: 0 20px 20px;
    white-space: pre-wrap;
    word-wrap: break-all;
    overflow-wrap: anywhere;
  }
  &[tight] &-container { padding: 0 10px }

  // 左右结构调整
  &[reverse] {
    flex-direction: row-reverse;
  }
  &[reverse] &-sider {
    border-right: 0;
    border-left: 1px solid var(--aigc-border-color);
  }
}
</style>