<script setup>
import fuzzy from '@/utils/fuzzy'
import Icon from '@ant-design/icons-vue'
import { getCourseTocResource, getCourseTocHomework } from '@/api/course'

// 是否微课
const isLesson = inject('lesson')

// 当前组件名称，循环嵌套使用
defineOptions({ name: 'CourseToc' })

// 组件属性
const props = defineProps({
  data: Array,
  level: { type: Number, default: 0 }
})

// 默认展开全部
const activeKey = ref()
watch(() => props.data, (value) => {
  activeKey.value = value?.map(e => e.id)
}, { immediate: true })
</script>

<template>
  <a-collapse
    v-if="data?.length > 0"
    v-model:activeKey="activeKey"
    collapsible="header"
    :class="{ 'level-1': level == 0, 'level-2': level == 1, 'level-3': level == 2, 'level-4': level > 2 }"
    class="course-toc"
    ghost
  >
    <!--  :show-arrow="level < 2" -->
    <a-collapse-panel v-for="item in data" :key="item.id" :header="item.name">
      <div v-if="item?.resources?.length > 0 || item?.homeworks?.length > 0" class="course-toc-content">
        <!-- 课件列表 -->
        <div v-for="resource in item.resources" class="course-toc-content-item">
          <router-link :to="{ name: isLesson ? 'LessonStudy' : 'CourseStudy', params: {path: fuzzy.encrypt({courseId: item.courseId, categoryId: item.id, resourceId: resource.resourceId})}}">{{ resource.resourceName }}</router-link>
          <a-tag v-if="resource.isRequired" :bordered="false" color="blue">必学</a-tag>
          <a-tag v-else :bordered="false" color="default">选学</a-tag>
        </div>
        <!-- 作业列表 -->
        <div v-for="homework in item.homeworks" class="course-toc-content-item">
          <a-tag color="warning">作业</a-tag>
          <router-link :to="{ name: isLesson ? 'LessonExam' : 'CourseExam', params: {path: fuzzy.encrypt({courseId: item.courseId, categoryId: item.id, homeworkId: homework.homeworkId})}}">{{ homework.homeworkTitle }}</router-link>
          <a-tag v-if="homework.isRequired" :bordered="false" color="blue">必学</a-tag>
          <a-tag v-else :bordered="false" color="default">选学</a-tag>
        </div>
      </div>
      <!-- 嵌套使用 -->
      <course-toc :data="item.children" :level="level+1" />
    </a-collapse-panel>
    <template #expandIcon="{ isActive }">
      <span><ph-caret-right weight="bold" :style="{transform:isActive?'rotate(90deg)':''}" /></span>
    </template>
  </a-collapse>
</template>

<style lang="less" scoped>
.course-toc {
  :deep(.ant-collapse-header) {
    align-items: center;
    padding: 10px 12px;
    font-weight: 500;
    border-radius: 6px !important;
    background: var(--aigc-background-secondary-color);
    &[aria-expanded=false] {
      margin-bottom: 8px;
    }
  }
  .ant-tag { margin: 0 }
  :deep(.ant-collapse-content-box) {
    padding: 8px 0 !important;
  }

  &.level-2, &.level-3 {
    :deep(.ant-collapse-header) {
      background: transparent;
    }
  }
  &.level-2 {
    :deep(.ant-collapse-content-box) {
      padding-left: 36px !important;
    }
  }
  &.level-3 {
    :deep(.ant-collapse-content-box) {
      padding: 4px 0 !important;
    }
  }
  &.level-4 {
    :deep(.ant-collapse-header) {
      padding: 8px 16px;
    }
    :deep(.ant-collapse-content-box) {
      padding-left: 16px !important;
      // padding: 4px 0 !important;
    }
  }

  &-content {
    display: flex;
    flex-direction: column;
    gap: 4px;
    // margin: 8px 0;
    padding: 8px 0;
    border-radius: 4px;
    background: var(--aigc-background-color);

    &-item {
      display: flex;
      align-items: center;
      gap: 8px;
      line-height: 32px;
      padding: 0 16px;
    }
  }
}
</style>
