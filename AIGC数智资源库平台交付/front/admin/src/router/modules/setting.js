export default [
  {
    path: 'setting',
    name: 'Setting',
    roles: ['admin'],
    redirect: { name: 'DashboardSetting' },
    meta: { title: '配置中心', icon: 'ph-gear-six', sort: 100 },
    children: [
      {
        path: '',
        name: 'DashboardSetting',
        component: () => import('@/views/setting/dashboard/index.vue'),
        meta: { title: '专业群首页', icon: 'ph-laptop', keepAlive: true, menu: true },
      },
      {
        path: 'profession',
        name: 'ProfessionSetting',
        component: () => import('@/views/setting/profession/index.vue'),
        meta: { title: '专业群园地', icon: 'ph-farm', keepAlive: true, menu: true },
      },
      // {
      //   path: 'org/teacher',
      //   name: 'orgTeacher',
      //   component: () => import('@/views/setting/org/teacher/index.vue'),
      //   meta: { title: '教师团队', icon: 'ph-chalkboard-teacher', menu: true },
      // },
      // {
      //   path: 'org/student',
      //   name: 'orgStudent',
      //   component: () => import('@/views/setting/org/student/index.vue'),
      //   meta: { title: '学生组织', icon: 'ph-student', menu: true },
      // },
      {
        path: 'storage',
        name: 'StorageSetting',
        component: () => import('@/views/setting/storage/index.vue'),
        meta: { title: '存储管理', icon: 'ph-database', keepAlive: true, menu: true },
      },
      {
        path: 'system',
        name: 'SystemSetting',
        component: () => import('@/views/setting/system/index.vue'),
        meta: { title: '系统配置', icon: 'ph-gear', keepAlive: true, menu: true },
      },
    ]
  },
]
