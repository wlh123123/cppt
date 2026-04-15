<script setup>
const props = defineProps({
  // 已选择几项，默认0不显示
  total: { type: Number, default: 0 },
})

provide('button-theme', 'primary')
</script>

<template>
  <t-space align="center" :size="0" class="page-batch-bar">
    <template v-if="total">
      <div class="page-batch-total">已选{{ total }}项</div>
      <t-divider layout="vertical" />
    </template>
    <slot />
  </t-space>
</template>

<style lang="less" scoped>
.page-batch-bar {
  display: flex;
  color: var(--td-brand-color);
  background-color: var(--td-brand-color-1);
  border-radius: 999px;
  padding-left: var(--td-comp-paddingLR-l);
  padding-right: var(--td-comp-paddingLR-xxs);
  min-height: var(--td-comp-size-l);

  .page-batch-total {
    // flex-shrink: 0;
    white-space: nowrap;
    // min-width: 50px;
  }
  .t-divider {
    margin-right: var(--td-comp-margin-s);
    border-left-color: var(--td-brand-color-5);
  }

  :deep(.t-button--variant-text) {
    padding-left: var(--td-comp-paddingLR-s);
    padding-right: var(--td-comp-paddingLR-s);

    .t-button__suffix:not(:empty) { margin-left: 0 }
    .t-button__text { margin-left: 5px; }

    &:active, &:focus { box-shadow: none !important }
  }
}
</style>
