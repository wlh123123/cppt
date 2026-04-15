import { useUserStore } from '@/store'

// 自动导入modules文件夹下所有菜单文件
const modules = import.meta.glob('./modules/*.js', { eager: true })

const routers = []
Object.values(modules).forEach(mod => {
  routers.push(...mod.default)
})

// 菜单排序
routers.sort((a,b) => (a.meta?.sort || 100) - (b.meta?.sort || 100))

// 暴露给侧边栏
export const getMenuRouters = (routes = routers) => {
  // 过滤不必要的菜单
  routes = routes.filter(e => !e.hidden && (e?.meta?.menu || e?.meta?.sort))

  // 用户信息
  const { roles, isSuper, hasPermission } = useUserStore()

  // 超级管理员
  if (isSuper) {
    return routes
  }

  // 过滤角色权限菜单
  return routes.filter(route => {
    return hasPermission(roles, route)
  })
}

export default [
  {
    path: '/g:channel(\\d+)',
    component: () => import('@/layouts/index.vue'),
    meta: { requiredAuth: true },
    children: routers
  },
  {
    path: '/g:channel(\\d+)/authorize/:path?',
    name: 'authorize',
    component: () => import('@/views/authorize/index.vue')
  },
]

