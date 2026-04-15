export default [
  {
    path: 'course',
    name: 'Course',
    // component: () => import('@/views/course/index.vue'),
    redirect: { name: 'Courses' },
    meta: { title: '课程中心', icon: 'ph-book-open', sort: 15 },
    children: [
      {
        path: '',
        name: 'Courses',
        component: () => import('@/views/course/index.vue'),
        meta: { keepAlive: true, hideSider: true },
      },
      // 以下是子页
      {
        path: 'create',
        name: 'CreateCourse',
        component: () => import('@/views/course/create/index.vue'),
        meta: { title: '创建课程', hideSider: true },
      },
      {
        path: ':courseId(\\d+)/cate/:categoryId(\\d+)/homework/:homeworkId(\\d+)',
        name: 'CourseSubmissions',
        component: () => import('@/views/course/detail/homework/submission.vue'),
        meta: { title: '作业列表', hideSider: true }
      },
      {
        path: ':courseId(\\d+)/review/:submissionId(\\d+)',
        name: 'CourseSubmissionReview',
        component: () => import('@/views/course/detail/homework/review.vue'),
        meta: { title: '批阅作业', hideSider: true }
      },
      {
        path: ':id(\\d+)',
        name: 'UpdateCourse',
        redirect: { name: 'CourseBasic' },//to => `/course/${to.params.id}/index`,
        component: () => import('@/views/course/detail/index.vue'),
        meta: { hideSider: true },
        children: [
          {
            path: '',
            name: 'CourseBasic',
            component: () => import('@/views/course/detail/basic.vue'),
            meta: { title: '基本信息' }
          },
          {
            path: 'summary',
            name: 'CourseSummary',
            component: () => import('@/views/course/detail/summary.vue'),
            meta: { title: '课程概述' }
          },
          {
            path: 'student',
            name: 'CourseStudent',
            component: () => import('@/views/course/detail/student/index.vue'),
            meta: { title: '学生管理' }
          },
          {
            path: 'category',
            name: 'CourseCategory',
            component: () => import('@/views/course/detail/category/index.vue'),
            meta: { title: '课程目录' }
          },
          {
            path: 'homework',
            name: 'CourseHomework',
            component: () => import('@/views/course/detail/homework/index.vue'),
            meta: { title: '课程作业' },
            children: [
              
            ]
          },
          // {
          //   path: 'dashboard',
          //   name: 'CourseDashboard',
          //   component: () => import('@/views/course/detail/dashboard/index.vue'),
          //   meta: { title: '数据看板' }
          // },
          // {
          //   path: 'knowledge',
          //   name: 'CourseKnowledge',
          //   component: () => import('@/views/course/detail/knowledge/index.vue'),
          //   meta: { title: '知识图谱' }
          // }
        ]
      }
    ]
  }
]
