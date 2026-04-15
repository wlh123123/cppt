import http from './http'

/**
 * 获取编目列表
 * 
 * return Promise
 */
export const getCatalogs = () => {
  return http.get('/resource/catalog/list')
}

/**
 * 获取综合搜索的编目列表
 * 
 * return Promise
 */
export const getCatalogsEnabled = (params) => {
  return http.get('/resource/catalog/uenabled', { params })
}

/**
 * 创建编目
 * 
 * @param object data
 * return Promise
 */
export const create = (data) => {
  data.attributes = data.attributes || []
  return http.post('/resource/catalog', data)
}

/**
 * 更新编目
 * 
 * @param object data
 * return Promise
 */
export const update = (id, data) => {
  data.attributes = data.attributes || []
  return http.put(`/resource/catalog/${id}`, data)
}

/**
 * 批量删除编目
 * 
 * @param array data 编目ID列表
 * return Promise
 */
export const remove = (data) => {
  return http.delete('/resource/catalog/batch', { data })
}
