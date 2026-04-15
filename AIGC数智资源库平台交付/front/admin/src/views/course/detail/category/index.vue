<script setup>
import { useCourseTocStore } from '@/store'
import courseResource from './components/resource/index.vue'
import courseHomework from './components/homework/index.vue'

// 频道：课程/微课
import { getChannel } from '../../channel'
const channel = getChannel()

// 课程基础数据
const course = inject('course')
const courseId = course.value.courseId
const categoryId = ref(0)

// 目录操作对象，含4个方法 { load, create, update, remove }
const categoryStore = useCourseTocStore(courseId)

// 课程目录的知识点
const knowledges = ref([
  { label: '控制程序编写的基本方法', value: '控制程序编写的基本方法' },
  { label: '有效的文献查找方法', value: '有效的文献查找方法' }
])

// 提供数据给子组件
provide('courseId', courseId)
provide('categoryId', categoryId)
provide('knowledges', knowledges)
</script>

<template>
  <s-page id="course-category" class="page-course-category">
    <!-- 左侧课程目录 -->
    <template #aside>
      <s-category v-model:active="categoryId" :type="categoryStore" :title="channel.title" type-name="目录" editable style="background:white" />
    </template>

    <div v-if="categoryId" class="content">
      <!-- 资源管理 -->
      <course-resource />
      <!-- 作业管理 -->
      <course-homework />
    </div>
  </s-page>
</template>

<style lang="less" scoped>
.s-page {
  background: var(--td-gray-color-1);

  .card {
    display: flex;
    flex-direction: column;
    gap:16px;
    padding: 12px 16px;
    border-radius: 8px;
    background: #FFFFFF;
    +.card { margin-top: 16px }

    &-title {
      display: flex;
      gap: 8px;

      &:before {
        content: '';
        width: 4px;
        margin: 4px 0;
        border-radius: 100px;
        overflow: hidden;
        background: var(--td-brand-color-7);
      }
    }
  }
}
</style>