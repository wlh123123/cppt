<script setup>
defineProps({ title: String })
</script>

<template>
  <t-tabs default-value="0">
    <t-tab-panel :label="title" value="0" />
  </t-tabs>
</template>

<style lang="less" scoped>
.t-tabs :deep(.t-tabs__nav-container) {
  padding-left: var(--td-comp-paddingLR-m);
}
</style>
