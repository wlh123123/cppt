import http from './http'
import { useUserStore } from '@/store'

// 登录账户接口

/**
 * 获取登录账号基本信息
 * 
 * @param bool requiredAuth 是否需要授权
 * @return Promise
 */
export const getUserInfo = (requiredAuth = true) => {
  return http.get('/user/me', { silent: !requiredAuth }).then(e => e?.data)
}

/**
 * 记录访问痕迹
 */
export const track = (data) => {
  return useUserStore().token ? http.put(`/course/front/foot/records`, data , { silent: true }) : null
}
