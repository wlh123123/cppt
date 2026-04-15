<script setup>
import { useInfiniteScroll } from '@vueuse/core'
import { PhTrashSimple } from '@phosphor-icons/vue'
import useMessageApi from '@/api/message'

// 使用组件功能接口，操作成功更新表格
const api = useMessageApi()
const defaultParams = {page: 1, pageSize: 20 }

const visible = defineModel('visible')
// 未读数量
const unreadCount = defineModel()
// 是否只查看未读消息
const unreadonly = ref(false)

// 消息列表
const data = ref([])
const hasNextPage = ref(true)

// 消息对象
const messageRef = useTemplateRef('message')
const loading = ref(false)
const { reset } = useInfiniteScroll(
  messageRef,
  () => {
    const params = { ...defaultParams }
    unreadonly.value && (params.isRead = 0)

    loading.value = true
    return api.load(params).then(e => {
      const { page = 1, totalPage = 1, items } = e.data
      hasNextPage.value = page < totalPage
      data.value.push(...items)
    })
    .finally(() => loading.value = false)
  }, { distance: 50, canLoadMore: () => hasNextPage.value }
)

// 设置已读
const read = (index = null) => {
  const message = data.value[index]
  if (0 == message?.isRead) {
    api.update('READ', message.messageId).then(e => {
      message.isRead = 1
      unreadCount.value = unreadCount.value - 1
    })
  }
}

// 删除消息
const remove = (index = null) => {
  // 删除全部
  if (index == null) {
    return api.update('DELETE').then(e => {
      unreadCount.value = 0
      data.value = 0
    })
  }

  // 删除一条
  const message = data.value[index]
  return api.update('DELETE', message.messageId).then(e => {
    // 如果删除未读消息需要扣减一个未读数量
    if (0 == message?.isRead) {
      unreadCount.value = unreadCount.value - 1
    }
    // 从内存中删除消息
    data.value = data.value.filter((_,offset) => index != offset)
  })
}

// 重新加载，切换未读状态或组件显示时
watch([unreadonly, visible] , () => {
  if (visible.value) {
    hasNextPage.value = true
    data.value = []
    reset()
  }
})

// 获取未读数量
const loadUnreadCount = () => api.unread().then(e => unreadCount.value = e)
const unreadInterval = setInterval(loadUnreadCount, 3e4)
loadUnreadCount()

// 操作菜单
const options = [
  { content: '删除', value: 'remove', prefixIcon: () => h(PhTrashSimple) }
]
</script>

<template>
  <t-drawer
    v-model:visible="visible"
    placement="left"
    size="400px"
    :footer="false"
  >
    <template #header>
      <h4 class="header">全部通知</h4>
      <div class="action">
        <!-- <t-button
          @click="read()"
          theme="default" variant="text" shape="circle" shadowless>
          <template #icon><ph-broom weight="bold" /></template>
        </t-button>
        <t-button
          @click="remove()"
          theme="default" variant="text" shape="circle" shadowless>
          <template #icon><ph-trash-simple weight="bold" /></template>
        </t-button> -->
        <t-switch v-model="unreadonly" size="small"></t-switch>
        <span>仅看未读</span>
      </div>
    </template>

    <t-loading :loading="loading" size="small">
      <div ref="message" class="messages">
        <div v-for="(message,index) in data" class="message">
          <div class="message-body">
            <t-badge dot :count="0 == message?.isRead ? 1 : 0" :offset="[0, 5]">
              <h4 @click="read(index)" :class="{read: 0 != message?.isRead}">{{ message.messageContent }}</h4>
            </t-badge>
            <div class="message-time">{{ message.updateTime }}</div>
          </div>
          <t-dropdown :options="options" trigger="click" @click="remove(index)" :popupProps="{attach: () => messageRef}">
            <s-button icon="ph-dots-three-vertical" size="small" />
          </t-dropdown>
        </div>
      </div>
    </t-loading>
  </t-drawer>
</template>

<style lang="less" scoped>
.header {
  flex: 1;

  +.action {
    display: flex;
    align-items: center;
    gap: 6px;
    font: var(--td-font-body-medium);
  }
}

.messages {
  display: flex;
  flex-direction: column;
  gap: 12px;

  .message {
    display: flex;
    gap: 6px;
    &-body {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 4px;
      
      h4 {
        cursor: pointer;
        text-wrap: wrap;
      }
      .read {
        color: var(--td-gray-color-6);
      }
    }
    &-time {
      font-size: .85em;
      color: var(--td-text-color-placeholder);
    }
  }
}
</style>