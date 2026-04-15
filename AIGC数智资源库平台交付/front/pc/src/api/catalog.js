import http from './http'

/**
 * 获取综合搜索的编目列表
 * 
 * return Promise
 */
export const getCatalogs = (params) => {
  return http.get('/resource/catalog/uenabled', { params })
}

/**
 * 获取标签列表
 */
export function getTags(params) {
  return http.get('/tags', { params })
}