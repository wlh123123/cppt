export default [
  {
    path: 'cppt',
    name: 'Cppt',
    redirect: { name: 'CpptAssessments' },
    meta: { title: '测评与报告', icon: 'ph-exam', sort: 11 },
    children: [
      {
        path: 'assessments',
        name: 'CpptAssessments',
        component: () => import('@/views/cppt/iframe.vue'),
        meta: { title: '测评管理', menu: true, cpptPath: 'index.html?sub=assessment-mgmt' },
      },
      {
        path: 'papers',
        name: 'CpptPapers',
        component: () => import('@/views/cppt/iframe.vue'),
        meta: { title: '试卷库', menu: true, cpptPath: 'index.html?sub=paper-mgmt' },
      },
      {
        path: 'question-bank',
        name: 'CpptQuestionBank',
        component: () => import('@/views/cppt/iframe.vue'),
        meta: { title: '题库管理', menu: true, cpptPath: 'index.html?sub=question-bank' },
      },
      {
        path: 'homeworks',
        name: 'CpptHomeworks',
        component: () => import('@/views/cppt/iframe.vue'),
        meta: { title: '作业库', menu: true, cpptPath: 'index.html?sub=homework-library' },
      },
      {
        path: 'marking',
        name: 'CpptMarking',
        component: () => import('@/views/cppt/iframe.vue'),
        meta: { title: '教师阅卷', menu: true, cpptPath: 'index.html?sub=marking-tasks' },
      },
      {
        path: 'reports',
        name: 'CpptReports',
        component: () => import('@/views/cppt/iframe.vue'),
        meta: { title: '报告库', menu: true, cpptPath: 'index.html?sub=report-library' },
      },
      {
        path: 'report-templates',
        name: 'CpptReportTemplates',
        component: () => import('@/views/cppt/iframe.vue'),
        meta: { title: '报告模板', menu: true, cpptPath: 'index.html?sub=report-templates' },
      },
      {
        path: 'job-models',
        name: 'CpptJobModels',
        component: () => import('@/views/cppt/iframe.vue'),
        meta: { title: '岗位模型', menu: true, cpptPath: 'index.html?sub=job-model-mgmt' },
      },
      {
        path: 'wrong-items',
        name: 'CpptWrongItems',
        component: () => import('@/views/cppt/iframe.vue'),
        meta: { title: '错题中心', menu: true, cpptPath: 'wrong-items.html' },
      },
    ],
  },
]
