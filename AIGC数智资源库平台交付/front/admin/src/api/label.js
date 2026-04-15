import http from './http'

/**
 * 查询标签列表
 *
 * return Promise
 */
export function getLabels() {
  return http.get('/resource/tag/list')
}

// // 查询标签树形结构
// export function getLabelTree(params) {
//   return http.get('/resource/tag/tree', { params })
// }

/**
 * 新增标签
 * 
 * @param object data
 * return Promise
 */
export function create(data) {
  return http.post('/resource/tag', data)
}

/**
 * 编辑标签
 * 
 * @param object data
 * return Promise
 */
export function update(data) {
  return http.put('/resource/tag', data)
}

/**
 * 删除标签
 * 
 * @todo 把ID数组放在请求地址可能引起不必要的麻烦
 * @param int|array id 标签ID
 * return Promise
 */
export function remove(ids) {
  return http.delete(`/resource/tag/${ids}`)
}
