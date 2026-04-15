import { defineStore } from 'pinia'
import router, { asyncRoutes } from '@/router'
import { useConfrimDialog } from '@/composables'
import { oauth } from '@/api/http'
import { getUserInfo } from '@/api/user'

// 权限检查函数
function hasPermission(roles, route) {
  if (route.roles) {
    return roles.some(role => route.roles.includes(role))
  }
  return true
}

// 根据角色生成路由
function filterRoutes(routes, roles = []) {
  routes.forEach(route => {
    if (hasPermission(roles, route)) {
      if (route.children) {
        filterRoutes(route.children, roles)
      }
    } else {
      router.removeRoute(route?.name)
    }
  })
}

export const useUserStore = defineStore('user', () => {
  // 专业群，默认是1，请勿改动
  const channel = ref(1)

  // 用于区分前后端的两个名称
  const tokenKey = ref('g1-token')

  // 用户登录状态控制变量，通讯用的AccessToken
  const token = ref()


  // 角色列表
  const roles = ref([])
  // 用户信息
  const userInfo = ref()
  // 是否超管
  const isSuper = ref(false)
  // const isTeacher = computed(() => userInfo.value?.roleList?.find(e => e.enname == 'teacher'))
  // const isStudent = computed(() => userInfo.value?.roleList?.find(e => e.enname == 'student'))

  // 登录：授权成功拿到Token
  const login = (channelId, value) => {
    channel.value = channelId
    tokenKey.value = `g${channelId}-token`
    localStorage.setItem(toValue(tokenKey), value)
    token.value = value

    return initUserInfo()
  }

  // 退出：切换账号
  const logout = () => {
    // 清空Token
    userInfo.value = null
    token.value = null
    localStorage.removeItem(toValue(tokenKey))

    // 跳去授权登录
    oauth()
  }

  // 检查用户并初始化，channel是专业群
  const checkUser = async (channelId = null) => {
    if (channelId) {
      channel.value = channelId
      tokenKey.value = `g${channelId}-token`
      token.value = localStorage.getItem(toValue(tokenKey))
    }

    if (!token.value) {
      oauth() // 跳去授权登录
    } else if (!userInfo.value) {
      await initUserInfo()
    }
  }

  // 初始化用户信息
  const initUserInfo = () => {
    return getUserInfo().then(async user => {
      userInfo.value = user
      isSuper.value = user?.isSuper || (user.username === 'admin') || user?.roleList?.find(e => e.enname == 'admin')

      // 超管用户拥有全部权限
      if (!isSuper.value) {
        roles.value = user?.roleList?.map(role => role.enname) || []
        filterRoutes(asyncRoutes, roles.value)

        if (roles.value?.includes('student')) {
          return useConfrimDialog({
            name: 'unAuthorized',
            header: '禁止登录',
            body: '抱歉，该账号禁止登录后台，请换个账号登录',
            confirmBtn: {
              content: '知道了',
              variant: 'base',
              theme: 'danger',
            },
            cancelBtn: null,
            closeBtn: false,
            closeOnEscKeydown: false,
            closeOnOverlayClick: false,
            width: 300,
            onConfirm() {
              logout()
            }
          })
        }
      }

      return user
    })
  }

  // 返回用户信息和函数
  return { channel, token, isSuper, roles, userInfo, login, logout, checkUser, hasPermission }
})
