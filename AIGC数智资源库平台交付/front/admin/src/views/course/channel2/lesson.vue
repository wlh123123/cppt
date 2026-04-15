<script setup>
provide('channel', {
  type: 1,
  name: 'lesson',
  title: '微课',

  // router
  Course: 'Lesson',
  Courses: 'Lessons',
  CreateCourse: 'CreateLesson',
  UpdateCourse: 'UpdateLesson',

  CourseDashboard: 'LessonDashboard',
  CourseBasic: 'LessonBasic',
  CourseSummary: 'LessonSummary',
  CourseStudent: 'LessonStudent',
  CourseCategory: 'LessonCategory',
  CourseDashboard: 'LessonDashboard',
  CourseHomework: 'LessonHomework',
})
</script>

<template>
  <router-view />
</template>
