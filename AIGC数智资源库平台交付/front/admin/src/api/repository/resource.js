import http from '../http'
import { getAuditStatus } from '@/types/auditStatus'

// ------- 资源库专用 -------

/**
 * 获取资源项目（文件夹+文件）
 * 
 * @param int id 资源库ID
 * @param mixed params 条件及分页参数
 * @return Promise
 */
export function getResourceItems(id, params) {
  return http.get(`/resource/items/${id}`, { params })
}

/**
 * 获取资源项目（只返回文件夹）
 * 
 * @param int id 资源库ID
 * @param mixed params 条件及分页参数
 * @return Promise
 */
export function getResourceFolder(id, params) {
  params.itemType = 'folder'
  return getResourceItems(id, params)
}

// ------- 资源文件接口 -------

/**
 * 综合搜索资源文件
 * 
 * @param mixed params 条件及分页参数
 * @return Promise
 */
export const searchResources = (data) => {
  return http.post('/resource/comp-search', data)
}

/**
 * 获取资源文件
 * 
 * @param mixed params 条件及分页参数
 * @return Promise
 */
export const getResources = (params) => {
  return http.get('/resource/resources', { params })
}

/**
 * 获取资源详情
 * 
 * @param int resourceId 资源ID
 * @return Promise
 */
export function getResourceDetail(resourceId) {
  return http.get(`/resource/detail/${resourceId}`)
} 

/**
 * 获取我上传的资源文件
 * 
 * @param mixed params 条件及分页参数
 * @param bool|null status 可选参数，false代表待审核，true代表已审核，不传则获取全部
 * @return Promise
 */
export function getMyResources(params = {}, status = null) {
  params.createdByMe = true
  if (Array.isArray(params?.auditStatus) && params?.auditStatus?.length > 0) {
    params.auditStatus = params.auditStatus.join(',')
  } else {
    params.auditStatus = getAuditStatus(status)
  }
  return getResources(params)
}

/**
 * 获取审批记录的资源文件
 * 
 * @param mixed params 条件及分页参数
 * @param bool|null status 可选参数，false代表待审核，true代表已审核，不传则获取全部
 * @return Promise
 */
export function getAuditResources(params = {}, status = null) {
  if (Array.isArray(params?.auditStatus) && params?.auditStatus?.length > 0) {
    params.auditStatus = params.auditStatus.join(',')
  } else {
    params.auditStatus = getAuditStatus(status)
  }
  return getResources(params)
}

/**
 * 获取已归档资源文件
 * 
 * @param mixed params 条件及分页参数
 * @return Promise
 */
export function getArchivedResources(params = {}) {
  params.archived = true
  return getResources(params)
}

/**
 * 获取我的收藏列表
 * 
 * @param mixed params 条件及分页参数
 * @return Promise
 */
export function getFavoritedResources(params = {}) {
  return http.get(`/resource/favorite/my`, { params })
}

/**
 * 获取资源关联编目
 * 
 * @param int id 资源ID
 * @return Promise
 */
export function getResourceCatalogs(id) {
  return http.get(`/resource/${id}/catalogs`)
}

/**
 * 获取编目关联资源
 * 
 * @param int id 编目ID
 * @param mixed params 分页参数
 * @return Promise
 */
export function getResourcesByCatalog(id, params) {
  return http.get(`/resource/resources/by-catalog/${id}`, { params })
}

/**
 * 获取资源关联标签
 * 
 * @param int id 资源ID
 * @return Promise
 */
export function getResourceLabels(id) {
  return http.get(`/resource/${id}/tags`)
}

/**
 * 获取标签关联资源
 * 
 * @param int id 标签ID
 * @param mixed params 分页参数
 * @return Promise
 */
export function getResourcesByLabel(id, params) {
  return http.get(`/resource/resources/by-tag/${id}`, { params })
}
