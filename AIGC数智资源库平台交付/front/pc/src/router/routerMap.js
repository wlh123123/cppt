import Layout from '@/layout'
import BlankLayout from '@/layout/blank'

export default [
  {
    path: '/g:channel(\\d+)',
    component: Layout,
    meta: {},
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/home/index.vue'),
        meta: { title: '专业群首页', keepAlive: true, menu: true }
      },
      {
        path: 'major/:file?',
        name: 'Major',
        component: () => import('@/views/major/index.vue'),
        meta: { title: '专业群园地', keepAlive: true, menu: true }
      },
      {
        path: 'course',
        name: 'Course',
        redirect: { name: 'Courses' },
        meta: { title: '课程中心', menu: true },
        children: [
          {
            path: '',
            name: 'Courses',
            component: () => import('@/views/course/index.vue'),
            meta: { title: '课程中心', keepAlive: true }
          },
          {
            path: 'study/:path',
            name: 'CourseStudy',
            component: () => import('@/views/course/study.vue'),
            meta: { title: '课程学习', keepAlive: true }
          },
          {
            path: 'exam/:path',
            name: 'CourseExam',
            component: () => import('@/views/course/exam.vue'),
            meta: { title: '课程作业', requiredAuth: true }
          },
          {
            path: ':path',
            name: 'CourseDetail',
            component: () => import('@/views/course/detail.vue'),
            meta: { title: '课程详情', keepAlive: true }
          },
        ]
      },
      {
        path: 'lesson',
        name: 'Lesson',
        redirect: { name: 'Lessons' },
        meta: { title: '微课中心', menu: true },
        children: [
          {
            path: '',
            name: 'Lessons',
            component: () => import('@/views/course/index.vue'),
            meta: { title: '微课中心', keepAlive: true }
          },
          {
            path: 'study/:path',
            name: 'LessonStudy',
            component: () => import('@/views/course/study.vue'),
            meta: { title: '微课学习', keepAlive: true }
          },
          {
            path: 'exam/:path',
            name: 'LessonExam',
            component: () => import('@/views/course/exam.vue'),
            meta: { title: '微课作业', requiredAuth: true }
          },
          {
            path: ':path',
            name: 'LessonDetail',
            component: () => import('@/views/course/detail.vue'),
            meta: { title: '微课详情', keepAlive: true }
          },
        ]
      },
      {
        path: 'homework',
        name: 'Homework',
        redirect: { name: 'Homeworks' },
        meta: { title: '作业中心', keepAlive: true, requiredAuth: true },
        children: [
          {
            path: '',
            name: 'Homeworks',
            component: () => import('@/views/homework/index.vue'),
            meta: { title: '作业中心', keepAlive: true }
          },
          {
            path: '',
            name: 'HomeworkExam',
            component: () => import('@/views/homework/exam.vue'),
            meta: { title: '作业测评' }
          },
        ]
      },
      {
        path: 'resource',
        name: 'Resource',
        component: () => import('@/views/resource/index.vue'),
        meta: { title: '素材中心', keepAlive: true, menu: true },
      },
      {
        path: 'notes/:type?',
        name: 'Notes',
        component: () => import('@/views/notes/index.vue'),
        meta: { title: '笔记中心', requiredAuth: true, menu: true }
      },
      {
        path: 'preview/:path',
        name: 'Preview',
        component: () => import('@/views/preview/index.vue'),
        meta: { title: '资源预览', keepAlive: true }
      }
    ]
  },
  {
    path: '/g:channel(\\d+)/authorize/:path?',
    name: 'authorize',
    component: () => import('@/views/authorize/index.vue')
  },
]
