export default [
  {
    path: 'resource',
    name: 'Resource',
    redirect: { name: 'Resources' },
    meta: { title: '素材管理', icon: 'ph-folder-open', sort: 5 },
    children: [
      {
        path: '',
        name: 'Resources',
        component: () => import('@/views/resource/home/index.vue'),
        meta: { title: '素材库', icon: 'ph-stack', keepAlive: true, menu: true }
      },{
        path: 'search',
        name: 'ResourceSearch',
        component: () => import('@/views/resource/search/index.vue'),
        meta: { title: '素材检索', icon: 'ph-binoculars', keepAlive: true, menu: true }
      },{
        path: 'archived',
        name: 'ResourceArchived',
        component: () => import('@/views/resource/archived/index.vue'),
        meta: { title: '已归档素材', icon: 'ph-archive', keepAlive: true, menu: true }
      },{
        path: 'favorites',
        name: 'ResourceFavor',
        component: () => import('@/views/resource/favorite/index.vue'),
        meta: { title: '我的收藏', icon: 'ph-star', keepAlive: true, menu: true }
      },{
        path: 'uploads',
        name: 'MyResource',
        component: () => import('@/views/resource/upload/index.vue'),
        meta: { title: '我的上传', icon: 'ph-upload-simple', keepAlive: true, menu: true }
      },{
        path: 'approval',
        name: 'AuthResource',
        roles: ['admin'],
        component: () => import('@/views/resource/approval/index.vue'),
        meta: { title: '我的审批', icon: 'ph-stamp', keepAlive: true, menu: true }
      },{
        path: 'label',
        name: 'ResourceLabel',
        roles: ['admin'],
        component: () => import('@/views/resource/label/index.vue'),
        meta: { title: '标签管理', icon: 'ph-tag', keepAlive: true, menu: true }
      },{
        path: 'catalog',
        name: 'ResourceCatalog',
        roles: ['admin'],
        component: () => import('@/views/resource/catalog/index.vue'),
        meta: { title: '编目管理', icon: 'ph-books', keepAlive: true, menu: true }
      },{
        path: 'preview/:id(\\d+)',
        name: 'PreviewResource',
        component: () => import('@/views/resource/preview/index.vue'),
        meta: { title: '查看素材', hideSider: true }
      }
    ]
  }
]
