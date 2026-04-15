<script setup>
import fuzzy from '@/utils/fuzzy'
import { useRouteParams } from '@vueuse/router'

const url = ref()

const path = useRouteParams('path')
watch(path, () => {
  if (path.value) {
    url.value = fuzzy.decrypt(toValue(path))
  }
}, { immediate: true })
</script>

<template>
  <!-- <div> -->
    <page-content class="page-preview">
      <fileview v-if="url" :url="url" class="page-preview-content" />
    </page-content>
  <!-- </div> -->
</template>

<style lang="less" scoped>
.page-preview {
  margin: 0 24px 24px;
}
</style>