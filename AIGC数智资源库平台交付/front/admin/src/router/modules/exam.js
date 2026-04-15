export default [
  {
    path: 'exam',
    name: 'Exam',
    redirect: { name: 'Question' },
    meta: { title: '测评中心', icon: 'ph-exam', sort: 10 },
    children: [
      {
        path: 'question',
        name: 'Question',
        redirect: { name: 'Questions' },
        // component: () => import('@/views/exam/questions/index.vue'),
        meta: { title: '习题库', icon: 'ph-quotes', menu: true },
        children: [
          {
            path: '',
            name: 'Questions',
            component: () => import('@/views/exam/questions/index.vue'),
            meta: { keepAlive: true },
          },
          {
            path: 'create',
            name: 'CreateQuestion',
            component: () => import('@/views/exam/questions/form.vue'),
            meta: { title: '创建题目', hideSider: true }
          },
          {
            path: ':id(\\d+)',
            name: 'UpdateQuestion',
            component: () => import('@/views/exam/questions/form.vue'),
            meta: { title: '编辑题目', hideSider: true }
          }
        ]
      },
      {
        path: 'homework',
        name: 'Homework',
        redirect: { name: 'Homeworks' },
        meta: { title: '作业库', icon: 'ph-book-open-user', menu: true },
        children: [
          {
            path: '',
            name: 'Homeworks',
            component: () => import('@/views/exam/homework/index.vue'),
            meta: { keepAlive: true },
          },
          {
            path: ':id(\\d+)',
            name: 'UpdateHomework',
            component: () => import('@/views/exam/homework/form.vue'),
            meta: { title: '作业设计', hideSider: true }
          },
          {
            path: ':id(\\d+)/preview',
            name: 'PreviewHomework',
            component: () => import('@/views/exam/homework/preview.vue'),
            meta: { title: '作业预览', hideSider: true }
          }
        ]
      // }, {
      //   path: 'works',
      //   name: 'Works',
      //   meta: { title: '岗位测评', icon: 'ph-signpost', menu: true },
      },
    ]
  }
]
