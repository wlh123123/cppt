import router from '@/router'
import { defineStore } from 'pinia'
import { PhUserSwitch } from '@phosphor-icons/vue'
import { oauth } from '@/api/http'
import { getUserInfo, track } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  // 专业群，默认是1，请勿改动
  const channel = ref(1)

  // 用于区分前后端的两个名称
  const tokenKey = ref('g1-student')
  
  // 用户登录状态控制变量，通讯用的AccessToken
  const token = ref()
  // 用户信息
  const userInfo = ref()
  // 是否管理员
  const isAdmin = computed(() => userInfo.value?.name == 'admin' || userInfo.value?.roleList?.find(e => e.enname == 'admin'))
  const isTeacher = computed(() => userInfo.value?.roleList?.find(e => e.enname == 'teacher'))
  const isStudent = computed(() => userInfo.value?.roleList?.find(e => e.enname == 'student'))

  // 登录：授权成功拿到Token
  const login = async (channelId, value) => {
    channel.value = channelId
    tokenKey.value = `g${channelId}-student`
    localStorage.setItem(toValue(tokenKey), value)
    token.value = value

    userInfo.value = await getUserInfo()
  }

  // 退出：切换账号
  const logout = () => {
    // 清空Token
    token.value = null
    userInfo.value = null
    localStorage.removeItem(toValue(tokenKey))

    // 当前路由
    const route = router.currentRoute.value
    // 当前路由需要身份验证，需要跳回到首页
    if (route?.meta?.requiredAuth) {
      router.replace({ name: 'Home' })
    }
  }

  // 检查用户并初始化
  const checkUser = async (channelId = null, requiredAuth = false) => {
    if (channelId) {
      channel.value = channelId
      tokenKey.value = `g${channelId}-student`
      token.value = localStorage.getItem(toValue(tokenKey))
    }

    if (!userInfo.value) {
      if (requiredAuth) {
        // 页面需要身份验证
        if (!token.value) {
          // 跳去授权登录
          return oauth()
        } else {
          // 初始化用户信息
          userInfo.value = await getUserInfo()
        }
      } else if (token.value) {
        // requiredAuth=false代表接口失败也不用跳去登录
        userInfo.value = await getUserInfo(false)
      }
    }
  }

  // 返回用户信息和函数
  return { channel, token, userInfo, isAdmin, isTeacher, isStudent, login, logout, checkUser, track }
})
