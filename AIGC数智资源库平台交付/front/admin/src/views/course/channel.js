// 课程和微课的路由和信息不同
const course = {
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
  CourseSubmission: 'CourseSubmissions',
  CourseSubmissionReview: 'CourseSubmissionReview',
}

const lesson = {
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
  CourseSubmission: 'LessonSubmissions',
  CourseSubmissionReview: 'LessonSubmissionReview',
}

export const getChannel = () => {
  if (useRoute().name.indexOf('Lesson') > -1) {
    return lesson
  } else {
    return course
  }
}
