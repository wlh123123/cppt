<template>
  <!-- #ifdef H5 -->
  <view v-html="$attrs.html" class="rich-text-content"></view>
  <!-- #endif -->
  <!-- #ifndef H5 -->
  <rich-text :nodes="$attrs.html" :selectable="false"></rich-text>
  <!-- #endif -->
</template>

<style>
  .rich-text-content {
    white-space: pre-wrap;
    word-wrap: break-all;
    overflow-wrap: anywhere;
  }
</style>