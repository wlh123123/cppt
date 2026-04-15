<script setup>
const unread = ref(false)
const setUnread = e => {
  unread.value = e
}
</script>

<template>
  <a-popover placement="bottom" trigger="click" class="message">
    <a-button shape="circle">
      <template #icon>
        <ph-bell-simple />
      </template>
    </a-button>

    <template #title>
      <flex :gap="8" justify="end" align="center" class="message-header">
        <h3 class="message-title">全部通知</h3>
        <!-- <div> -->
        <a-switch v-model:checked="unread" @change="setUnread" size="small" />
        <span>仅看未读</span>
        <!-- </div> -->
      </flex>
    </template>

    <template #content>
      <div class="message-content">你好啊</div>
    </template>
  </a-popover>
</template>

<style lang="less" scoped>
.message {
  :deep(.ant-popover-inner) {
    padding: 26px 22px;
  }
  
  &-title {
    flex: 1;
  }
  &-header {
    font-weight: 400;
  }
  &-content {
    width: 30vw;
    max-width: 450px;
  }
}
</style>
