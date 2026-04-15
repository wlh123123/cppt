import router from '@/router'
import http from '@/api/http'
import { useUserStore, useSystemStore } from '@/store'

// 加载进度条
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
NProgress.configure({ showSpinner: false })

// 路由导航守护
router.beforeEach(async (to, from) => {
  NProgress.start()

  const channel = to?.params?.channel
  if (channel) {
    // 专业群控制API接口地址
    if (channel > 1) {
      http.defaults.baseURL = import.meta.env.VITE_APP_BASE_API + channel
    }

    // 初始化系统公共配置参数
    await useSystemStore().init()

    // 是否需要验证身份
    const isRequiredAuth = to.matched.some(e => e?.meta?.requiredAuth)

    // 需要身份验证
    try {
      await useUserStore().checkUser(channel, isRequiredAuth)
    } catch (err) {
      if (isRequiredAuth) {
        return false
      }
    }

    // // 检查路由是否存在
    // const routeExists = router.getRoutes().some(route => 
    //   route.path === to.path || (to.name && route.name === to.name)
    // )

    // // 路由不存在
    // if (!routeExists) {
    //   return { path: '/' }
    // }
  }
})

// 路由导航守护
router.afterEach((to) => {
  // 组装平台名称和专业群名称
  const systemData = useSystemStore()?.data
  let appTitle = systemData?.title || import.meta.env.VITE_APP_TITLE
  if (systemData?.major) {
    appTitle = `${appTitle}(${systemData.major})`
  }

  // 设置页面标题
  const title = to?.meta?.title
  document.title = title ? `${title} - ${appTitle}` : appTitle

  NProgress.done()
})
