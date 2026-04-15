<script setup>
provide('channel', {
  type: 0,
  name: 'course',
  title: '课程',

  // router
  Course: 'Course',
  Courses: 'Courses',
  CreateCourse: 'CreateCourse',
  UpdateCourse: 'UpdateCourse',

  CourseDashboard: 'CourseDashboard',
  CourseBasic: 'CourseBasic',
  CourseSummary: 'CourseSummary',
  CourseStudent: 'CourseStudent',
  CourseCategory: 'CourseCategory',
  CourseDashboard: 'CourseDashboard',
  CourseHomework: 'CourseHomework',
})
</script>

<template>
  <router-view />
</template>
