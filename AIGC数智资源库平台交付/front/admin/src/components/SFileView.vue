<template>
    <iframe v-if="$attrs?.url" :src="$attrs?.url" frameborder="0"></iframe>
</template>

<style lang="less" scoped>
iframe {
  display: block;
  width: 100%;
  height: 100%;
  border: none;
}
</style>
