<script setup>
const emit = defineEmits(['nothing', 'click'])

defineProps({
  title: String,
  alwayShow: Boolean
})
</script>

<template>
  <div class="s-cell-title">
    <div class="s-cell-title-content">
      <a @click="$emit('click')">
        <slot name="icon" />
        <slot v-if="$slots.title" name="title" />
        <span v-else>{{ title }}</span>
      </a>
      <slot name="title-extra" />
    </div>

    <div class="s-cell-title-action"><slot /></div>
  </div>
</template>

<style lang="less" scoped>
.s-cell-title {
  display: flex;
  flex-wrap: nowrap;
  align-items: center;
  gap: 12px;
  flex: 1;

  &-content {
    flex: 1;
    min-width: 0;
    min-width: 160px;

    display: flex;
    flex-wrap: nowrap;
    align-items: center;
    gap: 8px;
    a {
      display: flex;
      align-items: center;
      gap: 4px;
      font-weight: 500;
      line-height: 26px;
      // min-width: 200px;
      text-align: left;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }

  // 默认不显示，但是会显示占位空间，显示是在表格行hover时才显示，见/style/tdesign/table.less
  &-action {
    flex-shrink: 0;
    // visibility: hidden;
  }
}
</style>
