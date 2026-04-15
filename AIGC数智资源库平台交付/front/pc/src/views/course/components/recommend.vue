<script setup>
import fuzzy from '@/utils/fuzzy'
import { getRecommendCourseList } from '@/api/course'

// 是否微课
const isLesson = inject('lesson')

const loading = ref(false)
const loadData = () => {
  loading.value = true
  return getRecommendCourseList(isLesson).then(e => {
    return e
  }).finally(() => loading.value = false)
}
</script>

<template>
  <a-spin :spinning="loading" :delay="700">
    <dynamic-table :load="loadData" type="list" hide-pagination>
      <template #default="{ list }">
        <div v-for="course in list" :key="course.courseId" class="recomment-course-title">
          <router-link :to="{name: isLesson ? 'LessonDetail' : 'CourseDetail', params: {path: fuzzy.encrypt(course.courseId)}}">
            {{ course.courseName }}
          </router-link>
        </div>
      </template>
    </dynamic-table>
  </a-spin>
</template>

<style lang="less" scoped>
.recomment-course-title {
  line-height: 1.6em;
  text-overflow: ellipsis;
  white-space: nowrap;
  overflow: hidden;
}
</style>
