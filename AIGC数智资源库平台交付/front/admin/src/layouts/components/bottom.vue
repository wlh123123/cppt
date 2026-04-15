<script setup>
import { PhDesktop, PhUserCircle, PhUserSwitch, PhTrayArrowDown } from '@phosphor-icons/vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { onClickOutside } from '@vueuse/core'
import { useConfrimDialog } from '@/composables'
import { hasRole } from '@/directive'
import { useUserStore, useSystemStore } from '@/store'
import useOrgSyncApi from '@/api/org/sync'
import MessageDrawer from './message.vue'

const { channel, userInfo, logout } = useUserStore()

// 打开消息通知
const active = ref(false)
// 未读数量
const unread = ref(0)

// 消息通知
const messageRef = useTemplateRef('message')
onClickOutside(messageRef, () => active.value = false, { ignore: ['#messageDrawer']})

const systemStore = useSystemStore()
// 用户菜单
const userOptions = [
  {
    content: '进入前台',
    prefixIcon: () => h(PhDesktop),
    onClick: () => {
      window.open(systemStore?.data?.client || `/g${toValue(channel)}`, `client${toValue(channel)}`)
    }
  },
  {
    content: '用户中心',
    prefixIcon: () => h(PhUserCircle),
    onClick: () => {
      systemStore?.data?.dashboard && window.open(systemStore.data.dashboard, 'user-center')
    }
  },
  { content: '切换账号', prefixIcon: () => h(PhUserSwitch), onClick: () => logout() },
]

// 同步组织架构
const sync = () => {
  let next = false
  useConfrimDialog({
    header: '同步组织架构',
    body: `从组织架构同步所有（含4种）：教师组织、教师信息、学生组织、学生信息`,
    // confirmBtn: { theme: 'danger' },
    width: 400,
    onConfirm: () => {
      if (next) {
        return useOrgSyncApi().update().then(e => {
          MessagePlugin.success(e?.message || '成功同步组织架构')
        })
      } else {
        throw 'next'
      }
    },
    onFail: (error, dialog) => {
      if (error == 'next' && dialog) {
        next = true
        nextTick(() => {
          dialog.update({
            header: `确定同步`,
            body: `同步可能会花较长时间，请耐心等待，切不可中途关闭或刷新页面`,
            confirmBtn: { content: '开始同步', theme: 'danger' },
          })
        })
      }
    }
  })
}
if (hasRole('admin')) {
  userOptions.push({ content: '同步组织架构', theme: 'error', prefixIcon: () => h(PhTrayArrowDown), onClick: () => sync() })
}
</script>

<template>
  <div class="app-sidebar-bottom">
    <t-badge :count="unread" :offset="[5, 10]" size="small">
      <a ref="message" class="message" :class="{active}" @click="active = true">
        <ph-bell-simple weight="bold" />
      </a>
    </t-badge>

    <t-dropdown :options="userOptions" placement="right-top" :min-column-width="88" :max-column-width="180">
      <s-avatar :name="userInfo.name" :avatar="userInfo.headUrl" size="large" />
    </t-dropdown>

    <message-drawer id="messageDrawer" v-model="unread" v-model:visible="active" />
  </div>
</template>

<style lang="less" scoped>
.app-sidebar-bottom {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;

  .message {
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 22px;
    width: var(--td-comp-size-xl);
    height: var(--td-comp-size-xl);
    border-radius: var(--td-comp-size-xl);
    color: var(--td-gray-color-5);

    // svg { font-size: 22px; }
    &.active, &:focus, &:hover {
      color: var(--td-brand-color-6);
      background: #FFFFFF;
      box-shadow: 0px 0px 0px 2px #4F46E540;
    }
  }

  :deep {
    &(.t-drawer--left) {
      --td-mask-active: #FFFFFF00;
      left: 80px;
    }
  }
}
</style>
