export default [
  {
    path: 'lesson',
    name: 'Lesson',
    redirect: { name: 'Lessons' },
    meta: { title: '微课中心', icon: 'ph-book-open-text', sort: 20 },
    children: [
      {
        path: '',
        name: 'Lessons',
        component: () => import('@/views/course/index.vue'),
        meta: { keepAlive: true, hideSider: true },
      },
      // 以下是子页
      {
        path: 'create',
        name: 'CreateLesson',
        component: () => import('@/views/course/create/index.vue'),
        meta: { title: '创建微课', hideSider: true },
      },
      {
        path: ':courseId(\\d+)/cate/:categoryId(\\d+)/homework/:homeworkId(\\d+)',
        name: 'LessonSubmissions',
        component: () => import('@/views/course/detail/homework/submission.vue'),
        meta: { title: '作业列表' }
      },
      {
        path: ':courseId(\\d+)/review/:submissionId(\\d+)',
        name: 'LessonSubmissionReview',
        component: () => import('@/views/course/detail/homework/review.vue'),
        meta: { title: '批阅作业' }
      },
      {
        path: ':id(\\d+)',
        name: 'UpdateLesson',
        redirect: { name: 'LessonBasic' },
        // redirect: to => `/lesson/${to.params.id}/index`,
        component: () => import('@/views/course/detail/index.vue'),
        meta: { hideSider: true },
        children: [
          {
            path: '',
            name: 'LessonBasic',
            component: () => import('@/views/course/detail/basic.vue'),
            meta: { title: '基本信息' }
          },
          {
            path: 'summary',
            name: 'LessonSummary',
            component: () => import('@/views/course/detail/summary.vue'),
            meta: { title: '微课概述' }
          },
          {
            path: 'student',
            name: 'LessonStudent',
            component: () => import('@/views/course/detail/student/index.vue'),
            meta: { title: '学生管理' }
          },
          {
            path: 'category',
            name: 'LessonCategory',
            component: () => import('@/views/course/detail/category/index.vue'),
            meta: { title: '微课目录' }
          },
          {
            path: 'homework',
            name: 'LessonHomework',
            component: () => import('@/views/course/detail/homework/index.vue'),
            meta: { title: '微课作业' }
          },
          // {
          //   path: 'dashboard',
          //   name: 'LessonDashboard',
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
