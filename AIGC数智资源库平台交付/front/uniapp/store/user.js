import { defineStore } from 'pinia'
import { getPage } from '@/core/page'
import userApi from '@/core/user'

const tokenKey = 'h5-token'

export const useUserStore = defineStore('user', () => {
  // 用户登录状态控制变量，通讯用的AccessToken
  const token = ref(uni.getStorageSync(tokenKey))
  // 用户信息
  const info = ref()
  // kkview
  const viewer = ref(false)
  // 是否学生
  const isStudent = computed(() => info.value?.roleList?.find(e => e.enname == 'student'))

  // 登录：授权成功拿到Token
  const login = (value) => {
    token.value = value
    uni.setStorageSync(tokenKey, value)
    // 初始化用户信息
    return getInfo()
  }
  
  // 退出：切换账号
  const logout = () => {
    token.value = null
    info.value = null
    uni.removeStorageSync(tokenKey)
  }
  
  // 获取用户信息
  const getInfo = async () => {
    if (token.value && !info.value) {
      await userApi.info().then(e => {
        info.value = e
      }).catch(e => {
        logout()
      })
    }
    
    if (info.value) {
      return info.value
    }
  }
  
  // 检查是否已经登录
  const checkLogin = async (message, callback, checkStudent = false) => {
    if (info.value) {
      if (checkStudent && !isStudent.value) {
        uni.showToast({ title: '仅限学生使用', icon: 'none' })
      } else if (callback instanceof Function) {
        if (!viewer.value) {
          await getPage('common').then(e => viewer.value = e?.viewer)
          console.log(viewer.value)
        }
        callback()
      }
    } else {
      uni.showModal({
        title: '温馨提示',
        content: message,
        success: (res) => {
          if (res.confirm) {
            uni.navigateTo({ url: '/pages/user/login' })
          }
        }
      })
    }
  }
  
  // 初始化
  const init = () => {
    if (!viewer.value) {
      return getPage('common').then(e => viewer.value = e?.viewer)
    }
  }
  
  // 记录足迹
  const track = (data) => {
    if (token.value) {
      return userApi.track(data)
    }
  }
  
  return {
    token, info, viewer, isStudent,
    login, logout, getInfo, checkLogin,
    track, init
   }
})
