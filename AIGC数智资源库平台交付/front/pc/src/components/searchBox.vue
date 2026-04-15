<script setup>
defineOptions({ inheritAttrs: false })
</script>

<template>
  <div class="search">
    <search-input v-bind="$attrs" />
  </div>
</template>

<style lang="less" scoped>
.search {
  padding: 30px 220px;
  border-radius: 20px;
  border-bottom: 1px solid #E2E8F0;
  opacity: 0.9;
  background: linear-gradient(270.22deg, rgba(79, 70, 229, 0.8) -0.06%, rgba(66, 56, 226, 0.4) 98.13%), radial-gradient(92.26% 92.26% at 50% 37.64%, rgba(239, 231, 255, 0.3) 0%, rgba(229, 244, 255, 0.3) 100%) /* warning: gradient uses a rotation that is not supported by CSS and may not behave as expected */;
}
</style>