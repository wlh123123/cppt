<script setup>
import Logo from './logo.vue'
import Bottom from './bottom.vue'
import { getMenuRouters } from '@/router/menus'

const menus = getMenuRouters()

const route = useRoute()
// // 当前选中的菜单
const menu = computed(() => route.matched.filter(e => e.name)[0] || null)
</script>

<template>
  <t-menu :value="menu?.name" width="80px" class="app-sidebar">
    <template v-for="menu in menus">
      <t-menu-item :value="menu.name" :to="menu" routerLink>
        <template #icon>
          <div class="icon">
            <component :is="`${menu.meta.icon}`" weight="bold" class="t-icon" />
          </div>
        </template>
        <div>{{ menu.meta.title }}</div>
      </t-menu-item>
    </template>

    <!-- Logo -->
    <template #logo>
      <logo />
    </template>
    <!-- 操作区 -->
    <template #operations>
      <bottom />
    </template>
  </t-menu>
</template>

<style lang="less" scoped>
.app-sidebar {
  background: var(--td-gray-color-2);
  border-right: 1px solid var(--td-gray-color-3);
  
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  user-select: none;
  
  .icon {
    display: flex;
    justify-content: center;
    align-items: center;
    width: var(--td-comp-size-xl);
    height: var(--td-comp-size-xl);
    border-radius: var(--td-comp-size-xl);
  }

  .t-menu__item:hover:not(.t-is-active) {
    .icon {
      background: white;
      box-shadow: 0px 0px 0px 4px #64748B40;
    }
  }
  .t-is-active {
    font-weight: 500;
    .icon {
      background: var(--td-brand-color-2);
    }
  }
  

  :deep {
    &(.t-menu) {
      // 菜单边距
      padding: var(--td-comp-paddingLR-l) var(--td-comp-paddingLR-m);
      // hover背景颜色
      --td-bg-color-container-hover: transparent;
      // active背景颜色
      --td-brand-color-light: transparent;
      // ripple水纹
      --td-bg-color-container-active: transparent;
    }
    // 隐藏滚动条
    &(.t-menu--scroll) {
      scrollbar-width: none; /* Firefox */
      -ms-overflow-style: none; /* IE and Edge */
      &::-webkit-scrollbar { display: none } /* WebKit浏览器 */
    }
    &(.t-menu__item) {
      display: flex;
      flex-direction: column;
      gap: 8px;
      padding: 0;
      height: auto;
      line-height: 1em;
      
      &:not(:first-child) {
        margin-top: var(--td-comp-margin-l);
      }
      .t-icon { margin-right: 0 }
    }
    &(.t-menu__logo:not(:empty)) {
      width: auto;
      justify-content: center;
      margin: 0 var(--td-comp-paddingLR-m);
    }
    &(.t-menu__operations) { border-top: 0 }
  }
}
</style>