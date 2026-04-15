import http from './http'

// 单点登录

/**
 * 生成授权地址
 * 
 * @param string redirectUrl 回跳地址
 * @return Promise
 */
export const getAuthUrl = (redirectUrl) => {
  const params = { redirectUrl }
  return http.get('/sso/getSsoAuthUrl', { params})
}

/**
 * 授权登录成功
 * 
 * 成功回跳地址会带ticket参数，用ticket去验证登录
 * 
 * @param string ticket 验签
 * @return Promise
 */
export const loginByTicket = (ticket) => {
  const params = { ticket }
  return http.get('/sso/doLoginByTicket', { params})
}
