import { createRouter, createWebHistory, createWebHashHistory } from 'vue-router'
import asyncRoutes from './menus'

// 公共路由
const constantRoutes = [
  {
    path: '/',
    redirect: '/g1',
    meta: { title: '数智微课' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/exception/404.vue')
  }
]

export { constantRoutes, asyncRoutes }

const router = createRouter({
  history: createWebHistory(import.meta.env.VITE_APP_BASE_DIR),
  // history: createWebHashHistory(),
  routes: [...asyncRoutes, ...constantRoutes],
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else if (to.hash) {
      return {
        el: to?.hash,
        behavior: 'smooth',
      }
    } else {
      return { top: 0 }
    }
  }
})

export default router
