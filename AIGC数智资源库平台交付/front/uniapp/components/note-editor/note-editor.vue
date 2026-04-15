<template>
  <view class="editor">
    <editor
      id="zeditor"
      class="ql-container"
      placeholder="请输入笔记"
      @ready="onEditorReady"></editor>
    <view class="editor-action">操作栏</view>
  </view>
</template>

<script setup>
  const model = defineModel()
  const emit = defineEmits(['ok', 'cancel', 'remove'])
  // const props = defineProps({
  //   content: String
  // })
  
  const editor = ref()
  const onEditorReady = () => {
    // #ifdef APP-PLUS || MP-WEIXIN || H5
      uni.createSelectorQuery().select(`#zeditor`).context((res) => {
        editor.value = res.context
        editor.value.setContents({ html: model.value ?? null })
      }).exec()
    // #endif
  }
</script>

<style lang="scss" scoped>
.editor {
  flex: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  
  &-action {
    flex-shrink: 0;
    display: flex;
    align-items: center;
  }
}
</style>