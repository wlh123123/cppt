<script setup>
import { getMenuRouters } from '@/router/menus'
import useCourseApi from '@/api/course'
import router from '@/router'

// 频道：课程/微课
import { getChannel } from '../channel'
const channel = getChannel()

// 获取课程详情
const course = ref()
provide('course', course)

const route = useRoute()
// 课程菜单
const menu = computed(() => route.matched[route.matched.length - 2])
// 课程左侧菜单
const menus = computed(() => menu.value?.children)
// 初始化数据
onMounted(() => {
  const { id } = route.params
  id && (menu.value.name == channel.UpdateCourse) && useCourseApi().find(id).then(e => course.value = e.data)
})
</script>

<template>
  <s-page v-if="course?.courseId" class="page-course" :title="course?.courseName" nav-back tight>
    <!-- 左边菜单 -->
    <template #aside>
      <t-menu :width="160">
        <template v-for="menu in menus">
          <t-menu-item :value="menu.name" :to="menu" :class="{'t-is-active': route.name == menu.name}" replace>{{ menu?.meta?.title }}</t-menu-item>
        </template>
      </t-menu>
    </template>

    <router-view />
  </s-page>
</template>

<style lang="less" scoped>
.page-course {
  .t-form {
    width: 60%;
    max-width: 960px;
    margin: 0 auto;
    padding-bottom: 20px;
  }

  &-bottom {
    display: flex;
    justify-content: center;
    padding: 20px;
    gap: 12px;
    box-shadow: 0px -1px 2px 0px #17171708;
    box-shadow: 0px -1px 3px 0px #1717170D;
  }
}
</style>
