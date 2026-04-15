import http from './http'

// 页面接口

/**
 * 获取页面内容
 * 
 * @param string name 页面名称
 * @return Promise
 */
export const getPage = (name) => {
  const params = { configKey: name }
  return http.get('/system/configs', params, { silent: true }).then(e => {
    return e?.data[0]?.configContent ? JSON.parse(e.data[0].configContent) : {}
  })
}
