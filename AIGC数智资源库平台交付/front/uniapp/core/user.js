import http from './http.js'

/**
 * 获取用户基本信息
 * 
 * @return Promise
 */
const info = (needLogin = false) => {
  return http.get('/user/me', {}, { silent: !needLogin }).then(e => e?.data)
}

/**
 * 记录访问痕迹
 */
const track = (data) => {
  return http.put(`/course/front/foot/records`, data , { silent: true })
}

/**
 * 用户登录
 * 
 * @return Promise
 */
const login = (username, password) => {
  return http.post('/sso/loginByAccount', { username, password })
  //.then(e => e?.data?.token)
}

export default { login, info, track }
