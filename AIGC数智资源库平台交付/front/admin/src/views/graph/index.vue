<script setup>
import { useSystemStore } from '@/store'
const { data } = useSystemStore()
</script>

<template>
  <!-- <div v-if="data.graph" class="s-page-graph"> -->
    <iframe
      v-if="data.graph"
      :src="data.graph"
      ref="iframeRef"
      frameborder="0"
      class="s-iframe-content" />
  <!-- </div> -->
</template>

<style lang="less" scoped>
.s-iframe-content {
  width: 100%;
  height: 100%;
}
</style>