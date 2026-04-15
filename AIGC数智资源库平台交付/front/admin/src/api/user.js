import http from './http'

// 登录账户接口

/**
 * 获取登录账号基本信息
 * 
 * @return Promise
 */
export const getUserInfo = () => {
  return http.get('/user/me').then(e => e?.data)
}
