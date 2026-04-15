export default [
  {
    path: '',
    name: 'Dashboard',
    component: () => import('@/views/dashboard/index.vue'),
    meta: { title: '工作台', icon: 'ph-gauge', keepAlive: true, sort: 1 },
  },
  // {
  //   path: 'graph',
  //   name: 'Graph',
  //   component: () => import('@/views/graph/index.vue'),
  //   meta: { title: '可视图谱', icon: 'ph-graph', sort: 2 },
  // },
  // {
  //   path: '/aibase',
  //   name: 'aiBase',
  //   component: () => import('@/views/ai/index.vue'),
  //   meta: { title: 'AI基座', icon: 'ph-head-circuit', frame: true },
  // },
]
