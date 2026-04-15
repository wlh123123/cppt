<script setup>
import sidebar from './components/sidebar.vue'
import secondMenu from './components/menu.vue'

const route = useRoute()
// 当前选中的菜单
const menu = computed(() => route.matched.filter(e => e.name)[0] || null)
// 是否路由配置不显示
const hide = computed(() => route.meta?.hideSider)

const excludeViews = ref(['CourseBasic', 'CourseSummary', 'CourseStudent', 'CourseCategory', 'CourseHomework', 'CourseDashboard','LessonBasic', 'LessonSummary', 'LessonStudent', 'LessonCategory', 'LessonHomework', 'LessonDashboard'])
</script>

<template>
  <div class="app-layout">
    <!-- 侧边栏 -->
    <sidebar class="app-sider" />
    <!-- 次级菜单 -->
    <!--  && menu?.children?.length" :data="menu -->
    <second-menu v-if="!hide" class="app-sider" />

    <!-- 内容区 -->
    <div class="app-content">
      <router-view v-slot="{ Component, route }">
        <keep-alive>
          <component v-if="route.meta.keepAlive" :is="Component" :key="route.name"/>
        </keep-alive>
        <component v-if="!route.meta.keepAlive" :is="Component" :key="route.name"/>
      </router-view>
    </div>

    <!-- 全局上传组件：简易版 -->
    <s-uploader />
  </div>
</template>

<style lang="less" scoped>
.app {
  &-layout {
    display: flex;
    align-items: stretch;
    width: 100vw;
    height: 100vh;
    // overflow: hidden;
    --td-bg-color-page: transparent;
  }
  &-sider {
    flex-shrink: 0;
  }
  &-content {
    flex: 1;
    overflow: hidden;
  }
}
</style>