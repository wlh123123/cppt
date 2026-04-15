import http from './http'

// 配置接口

/**
 * 获取配置
 * 
 * @param string name 配置项名称
 * @param boolean isJson 配置项内容是否是对象
 * @return Promise
 */
export const getConfig = (name, isJson = true) => {
  const params = { configKey: name }
  return http.get('/system/configs', { params }).then(e => {
    const content = e.data[0].configContent
    return isJson ? JSON.parse(content) : content
  })
}

/**
 * 更新配置
 * 
 * @param string name 配置项名称
 * @param string value 配置项内容
 * @return Promise
 */
export const setConfig = (name, value) => {
  if (value instanceof Object) {
    value = JSON.stringify(value)
  }
  const data = { configKey: name, configContent: value }
  return http.put('/system/configs', { items: [data] })
}
