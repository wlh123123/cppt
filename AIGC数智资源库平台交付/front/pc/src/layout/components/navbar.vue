<script setup>
import { storeToRefs } from 'pinia'
import { useRoute } from 'vue-router'
import { oauth } from '@/api/http'
import { useUserStore, useSystemStore } from '@/store'
import Message from './message'
import mobile from './mobile.vue'

// 从router读取菜单
import constantRoutes from '@/router/routerMap'
const menus = constantRoutes[0].children.filter(e => e?.meta?.menu && e?.meta?.title)
// 当前激活的菜单
const isActive = (name) => useRoute().matched.findLast(e => e.name == name)

// 当前登录用户信息
const userStore = useUserStore()
const { userInfo, channel, isAdmin, isTeacher } = storeToRefs(userStore)

// 系统信息
const system = useSystemStore()?.data

// 进入后台
const goDashboard = () => {
  window.open(system?.portal || `/dashboard/g${toValue(channel)}`, `dashboard${toValue(channel)}`)
}
</script>

<template>
  <flex justify="between" align="center" class="app-header select-none">
    <flex>
      <flex :gap="10" align="center" inline class="logo">
        <img src="@/assets/logo.svg" />
        <span>{{ system?.title || '数智微课' }}</span>
      </flex>
      <flex :gap="12" justify="evenly" align="center" class="navs">
        <RouterLink v-for="menu in menus" :to="menu" :class="{active: isActive(menu.name)}">
          {{ menu.meta.title }}
        </RouterLink>
      </flex>
    </flex>
    
    <flex :gap="8" justify="between" align="stretch">
      <!-- <message /> -->
      <!-- <a href="">
        <flex :gap="13" align="center" class="ai-agent">
          <span class="ai-text">AI 智能体</span>
          <img src="@/assets/ai-fill.svg" />
        </flex>
      </a> -->
      <mobile />
      <a-dropdown>
        <a @click="userInfo?.username ? null : oauth(true)">
          <flex :gap="4" align="center" class="user">
            <a-avatar v-if="userInfo?.headUrl" :src="userInfo.headUrl" :size="36" />
            <a-avatar v-else :size="36" style="background-color: var(--aigc-primary-color)">
              <template #icon><ph-student weight="fill" class="anticon" /></template>
            </a-avatar>
            <template v-if="userInfo?.username">
              <a-typography-text>{{ userInfo?.name ?? '未命名' }}</a-typography-text>
              <ph-caret-down />
            </template>
            <a-typography-text v-else>用户登录</a-typography-text>
          </flex>
        </a>
        <template v-if="userInfo?.username" #overlay>
          <a-menu>
            <!-- <a-menu-item label="" @click="">
              <flex :gap="8" align="center">
                <ph-user-circle class="anticon" />
                <span>个人中心</span>
              </flex>
            </a-menu-item> -->
            <a-menu-item v-if="isAdmin || isTeacher" label="" @click="goDashboard()">
              <flex :gap="8" align="center">
                <ph-gauge class="anticon" />
                <span>进入后台</span>
              </flex>
            </a-menu-item>
            <a-menu-item @click="userStore.logout()">
              <flex :gap="8" align="center">
                <ph-user-switch class="anticon" />
                <span>退出登录</span>
              </flex>
            </a-menu-item>
          </a-menu>
        </template>
      </a-dropdown>
    </flex>
  </flex>
</template>

<style lang="less" scoped>
.app-header {

  padding: 20px 24px;
  img { display: block }

  .logo {
    flex-shrink: 0;
    font-size: 24px;
    font-weight: 600;
    letter-space: -4%;
    color: var(--aigc-header-color);
    &-inner {
      position: relative;
      .ant-tag {
        position: absolute;
        top: -1em;
        right: 0em;
      }
    }
  }

  // 导航条
  .navs {
    flex-shrink: 0;
    padding: 4px;
    margin-left: 40px;
    border-radius: 100px;
    border: 1px solid #818CF8;
    background: #EEF2FF;

    a {
      color: #475569;
      font-size: 14px;
      font-weight: 400;
      line-height: 36px;
      padding: 0 12px;
      border-radius: 100px;

      &:hover {
        background: #C7D2FE;
      }
      &.active {
        color: #fff;
        font-weight: 600;
        background: linear-gradient(270deg, rgba(79, 70, 229, 0.2) 0%, #4F46E5 100%);
      }
    }
  }

  // 智能体按钮
  .ai-agent {
    font-size: 16px;
    font-weight: 500;
    letter-space: 0;
    //height: 42px;
    padding: 8px 12px;
    background: #E0E7FF;
    border-radius: 100px;

    .ai-text {
      color: transparent;
      background: linear-gradient(180deg, #9333EA 0%, #5D55E7 100%);
      -webkit-background-clip: text;
      background-clip: text;
    }
  }

  // 用户按钮
  .user {
    flex-shrink: 0;
    font-size: 12px;
    border-radius: 100px;
    padding: 4px 12px 4px 4px;
    background: var(--base-background-40, #FFFFFF66);
    border: 1px solid var(--greyscale-greyscale-50, #ECEFF3)
  }
}

</style>