<script setup>
const props = defineProps({
  title: String,
  width: {
    type: Number,
    default: 180
  },
  // 头部是否不要下划线
  borderless: Boolean
})
</script>

<template>
  <div class="s-page-sider">
    <!-- 头部标题 -->
    <div v-if="$slots.title || $slots.action || title" class="s-page-sider-header" :class="{ borderless }">
      <slot v-if="$slots.title" name="title" />
      <span v-else>{{ title }}</span>

      <slot name="action" />
    </div>

    <div class="s-page-sider-content">
      <slot />
    </div>

    <!-- 底部操作栏 -->
    <div v-if="$slots.footer" class="s-page-sider-footer">
      <slot name="footer" />
    </div>
  </div>
</template>

<style lang="less" scoped>
.s-page-sider {
  display: flex;
  flex-direction: column;
  height: 100%;
  width: 100%;

  &-header {
    flex-shrink: 0;
    display: flex;
    justify-content: space-between;
    align-items: center;
    border-bottom: 1px solid var(--td-gray-color-3);
    padding: var(--td-comp-paddingTB-s) 0;
    margin: 0 var(--td-comp-margin-m);
    color: var(--td-text-color-primary);
    font-weight: 500;
    &.borderless {
      border-bottom: 0;
    }
  }

  &-content {
    position: relative;
    flex: 1;
    padding: var(--td-comp-paddingTB-s) var(--td-comp-paddingLR-m) 0;
    overflow: auto;
  }

  &-footer {
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 8px 16px;
    box-shadow: 0px -1px 2px 0px #17171708;
    box-shadow: 0px -1px 3px 0px #1717170D;
    
    :deep(button) {
      flex: 1;
    }
  }
}
</style>