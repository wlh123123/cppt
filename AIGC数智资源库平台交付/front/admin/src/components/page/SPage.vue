<script setup>
import { storeToRefs } from 'pinia'
import { PhCaretLeft } from '@phosphor-icons/vue'
import { useSettingStore } from '@/store'

// 组件属性
const props = defineProps({
  title: String,
  tight: Boolean,
  borderless: Boolean,
  navBack: Boolean,
  id: { type: String, default: 's-page-content' }
})
// 二级菜单显示与隐藏
const { sider } = storeToRefs(useSettingStore())
</script>

<template>
  <!-- 页面：上中下 -->
  <div class="s-page">
    <!-- 头部 -->
    <div v-if="title || $slots.header" class="s-page-header" :class="{'hide-sider': !sider}">
      <template v-if="title">
        <div v-if="navBack" class="s-page-header-content">
          <t-space :size="8" align="center">
            <t-link theme="default" hover="color" @click="$router.back()"><PhCaretLeft weight="bold" class="t-icon" />返回</t-link>
            <h3>{{ title }}</h3>
          </t-space>
          <slot name="header-extra" />
        </div>
        <s-page-header v-else :tabs="[{label:title, value:0}]" :class="{borderless}" />
      </template>
      <slot name="header" />
    </div>

    <!-- 身体：左中右 -->
    <div class="s-page-body">
      <!-- 左侧栏 -->
      <div v-if="$slots.aside" class="s-page-aside">
        <slot name="aside" />
      </div>

      <!-- 内容区：上中下 -->
      <div class="s-page-container">
        <!-- 操作区 -->
        <div v-if="$slots.quick || $slots.batch || $slots.search" class="s-page-action">
          <slot name="quick" />
          <slot name="batch" />
          <div style="flex: auto"></div>
          <slot name="search" />
        </div>
        <!-- 第二行操作区 -->
        <div class="s-page-action-more">
          <slot name="more" />
        </div>

        <!-- 页面内容 -->
        <div :id="id" class="s-page-content" :class="{tight}">
          <slot />
        </div>

        <!-- 页面底部 -->
        <div v-if="$slots.footer" class="s-page-footer">
          <slot name="footer" />
        </div>
      </div>

      <!-- 右侧栏 -->
      <div v-if="$slots['aside-right']" class="s-page-aside right">
        <slot name="aside-right" />
      </div>
    </div>

    <!-- 底部 -->
    <div v-if="$slots.bottom" class="s-page-bottom">
      <slot name="bottom" />
    </div>
  </div>
</template>

<style lang="less" scoped>
// 上中下
.s-page {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;

  &-header, &-footer, &-bottom, &-aside, &-action, &-action-more {
    flex-shrink: 0;
  }
  // 左中右
  &-body {
    flex: 1;
    display: flex;
    overflow: hidden;
  }
  // 上中下
  &-container {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
  }
  &-content {
    flex: 1;
    // height: 100%;
    // width: 100%;
    overflow: auto;
    position: relative;
    // background: #F00;
    // margin-top: var(--td-comp-margin-s);
    &:not(.tight) {
      padding: 0 var(--td-comp-paddingLR-l) var(--td-comp-paddingTB-s);
      margin-top: var(--td-comp-margin-s);
    }
  }

  // 操作栏
  &-action {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    margin: var(--td-comp-margin-l) var(--td-comp-margin-l) 0;
    min-height: var(--td-comp-size-xl);
  }
  // 头部
  &-header {
    z-index: 1;
    box-shadow: 0px 1px 2px 0px #1717170F;
    box-shadow: 0px 1px 3px 0px #1717171A;
    :deep(.t-breadcrumb) {
      padding: var(--td-comp-paddingTB-s) var(--td-comp-paddingLR-l);
      border-bottom: 1px solid var(--td-gray-color-3);
      background: var(--td-gray-color-2);
      :depp(.t-breadcrumb__item:last-child) {
        color: var(--td-brand-color) !important;
      }
    }
    &-content {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 8px;
      height: 48px;
      padding: 0 var(--td-comp-paddingLR-l);
      border-bottom: 1px solid var(--td-gray-color-3);
      h3 { font-size: 16px; font-weight: 600 }
    }
    &.hide-sider {
      :deep(.t-tabs__nav-container) {
        padding-left: var(--td-size-12);
      }
      :deep(.t-breadcrumb) {
        height: 48px;
        padding-left: var(--td-size-12);
      }
    }
  }
  // 左右侧边
  &-aside {
    border-right: 1px solid var(--td-gray-color-3);
    &.right {
      border-right: 0;
      border-left: 1px solid var(--td-gray-color-3);
    }
  }
}
.borderless {
  // background: var(--td-gray-color-2);
  // 此处需在公共区域定义 /styles/tdesign/mixed.less
  :deep(.t-tabs__bar.t-is-top) {
    height: 0 !important;
  }
  :deep(.t-tabs__nav-item-wrapper.t-is-active) {
    padding-left: 0 !important;
    padding-right: 0 !important;
  }
}
</style>
