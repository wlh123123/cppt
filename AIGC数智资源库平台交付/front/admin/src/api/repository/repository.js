import http from '../http'

/**
 * 获取资源库列表
 * 
 * return Promise
 */
export const getRepositories = () => {
  return http.get('/resource/library/list')
}

/**
 * 添加资源库
 * 
 * @param object data
 * return Promise
 */
export const createRepository = (data) =>  {
  return http.post('/resource/library', data)
}

/**
 * 更新资源库
 * 
 * @param object data
 * return Promise
 */
export const updateRepository = (data) => {
  return http.put('/resource/library', data)
}

/**
 * 删除资源库
 * 
 * @param int id 资源库ID
 * return Promise
 */
export const deleteRepository = (id) => {
  return http.delete(`/resource/library/${id}`)
}
