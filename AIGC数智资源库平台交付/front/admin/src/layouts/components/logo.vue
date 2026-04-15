<script setup>
  import { useSystemStore } from '@/store'
  const major = useSystemStore()?.data?.major || 0
</script>

<template>
  <!-- <t-badge :count="major" color="#6366F1" size="small" shape="round"> -->
  <t-tooltip :content="major" theme="primary" placement="right">
    <div class="app-logo">
      <ph-books />
    </div>
  </t-tooltip>
  <!-- </t-badge> -->
</template>

<style lang="less" scoped>
.app-logo {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 36px;
  height: 36px;
  font-size: 20px;
  margin-left: 0;
  border-radius: 12px;
  background: linear-gradient(270deg, #4F46E500, var(--td-brand-color) 100%);
  border: 0.5px solid var(--td-gray-color-3);
  box-shadow: 0px 4px 8px 0px #4F46E51A;
  color: var(--td-text-color-anti);
}
</style>