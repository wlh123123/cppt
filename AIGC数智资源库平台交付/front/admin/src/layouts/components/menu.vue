<script setup>
import { storeToRefs } from 'pinia'
import { useSettingStore } from '@/store'
import { getMenuRouters } from '@/router/menus'

const props = defineProps({
  data: Object
})

const route = useRoute()
const menus = computed(() => getMenuRouters(route.matched[1]?.children))
const channel = computed(() => route.matched[1])
const menu = computed(() => route.matched[2] ?? null)


// 当前菜单
const settingStore = useSettingStore()
const { sider } = storeToRefs(settingStore)
// 切换显示隐藏
const toggle = () => {
  settingStore.sider = !sider.value
}
</script>

<template>
  <div v-if="menu" class="app-sidebar-menu">
    <t-menu v-if="sider" :value="menu?.name" :width="190" class="app-menu">
      <template v-for="menu in menus">
        <t-menu-item :value="menu.name" :to="menu" routerLink>
          <template #icon>
            <component :is="`${menu.meta.icon}`" class="t-icon" />
          </template>
          <div>{{ menu.meta.title }}</div>
        </t-menu-item>
      </template>
      <template #logo>
        <t-typography-title level="h6">{{ channel.meta.title }}</t-typography-title>
      </template>
    </t-menu>

    <!-- 显示隐藏二级菜单 -->
    <s-button :icon-tip="sider?'收起':'展开'" icon="ph-sidebar" icon-weight="bold" size="small" @click="toggle" class="sidebar-icon" :class="{ sider }" />
  </div>
</template>

<style lang="less" scoped>
.app-sidebar-menu {
  position: relative;
  height: 100%;

  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  user-select: none;

  .sidebar-icon {
    position: absolute;
    z-index: 9;
    top: 6px;
    right: var(--td-comp-paddingLR-s);

    &:not(.sider) {
      top: var(--td-comp-margin-m);
      left: var(--td-comp-margin-s);
    }
  }
}
.app-menu {
  // Logo标题高度
  --td-comp-size-xxxl: var(--td-comp-size-l);
  // menu整体左右距离
  --td-comp-paddingLR-s: 12px;
  --td-comp-paddingTB-l: 12px;
  // menu-item向上距离
  --td-comp-margin-xs: 8px;
  // hover背景颜色
  --td-bg-color-container-hover: var(--td-gray-color-3);
  // active背景颜色
  --td-brand-color-light: var(--td-brand-color-2);
  // ripple水纹
  --td-bg-color-container-active: transparent;

  border-right: 1px solid var(--td-gray-color-3);

  :deep {
    &(.t-menu__item) {
      padding: 0 8px;
    }
    &(.t-menu__logo:not(:empty)) {
      display: flex;
      --td-comp-margin-xxl: 0; // Logo左边边距
      margin: 0 var(--td-comp-paddingLR-s);
      width: auto;
    }
  }
}
</style>