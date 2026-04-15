import http from '../http'

// ------- 资源文件操作 -------

/**
 * 新建文件夹
 * 
 * @param string folderName 文件夹名称
 * @param int resourceLibraryId 资源库ID
 * @param int folderId 文件夹ID，不传代表资源库的根目录
 * @return Promise
 */
export const createFolder = (folderName, resourceLibraryId, folderId = null) => {
  const data = { folderName, resourceLibraryId }
  folderId && (data.parentFolderId = folderId)

  return http.post('/resource/folder', data)
}

/**
 * 修改文件名
 * 
 * @param object resources 文件object
 * @param string name 新名字
 * @return Promise
 */
export const rename = (resource, name) => {
  const { id, type } = resource
  const url = type ? `/resource/resources/${id}/name` : `resource/folder/folders/${id}/name`

  return http.put(url, { name })
}

/**
 * 收藏接口（收藏与取消收藏）
 * 
 * @param int|array resourceIds 单个或多个
 * @param bool favorite 操作类型，True代表添加收藏，False代表取消收藏
 * @return Promise
 */
export const batchFavorite = (resourceIds, favorite = true) => {
  resourceIds = Array.isArray(resourceIds) ? resourceIds : [resourceIds]

  return http.put(`resource/resources/favorite`, { resourceIds, favorite })
}

/**
 * 归档接口（归档与取消归档）
 * 
 * @param int|array resourceIds 单个或多个
 * @param bool archived 操作类型，True代表归档，False代表取消归档
 * @return Promise
 */
export const batchArchive = (resourceIds, archived = true) => {
  resourceIds = Array.isArray(resourceIds) ? resourceIds : [resourceIds]

  return http.put(`resource/resources/archive`, { resourceIds, archived: !!archived })
}

/**
 * 审批接口（通过与拒绝）
 * 
 * @param int|array resourceIds 单个或多个
 * @param string remark 拒绝审核的理由。传入代表拒绝审核，NULL时通过
 * @return Promise
 */
export const batchAudit = (resourceIds, remark = null) => {
  resourceIds = Array.isArray(resourceIds) ? resourceIds : [resourceIds]
  const action = null === remark ? 'APPROVE' : 'REJECT'

  return http.put(`resource/resources/audit`, { resourceIds, action, remark })
}

/**
 * 批量编辑编目
 * 
 * @param int|array resourceIds 单个或多个
 * @param array catalogs 编目数据
 * @param bool overwrite 是否覆盖，默认false代表追加
 * @return Promise
 */
export const batchCatalogs = (resourceIds, catalogs, overwrite = false) => {
  const action = overwrite ? 'overwrite' : 'append'

  return http.post(`resource/catalog/batch`, { resourceIds, catalogs, action })
}

/**
 * 批量编辑标签
 * 
 * @param int|array resourceIds 单个或多个
 * @param array tagIds 标签ID列表
 * @param bool overwrite 是否覆盖，默认false代表追加
 * @return Promise
 */
export const batchLabels = (resourceIds, tagIds, overwrite = false) => {
  const action = overwrite ? 'overwrite' : 'append'
  
  return http.post(`resource/tags/batch`, { resourceIds, tagIds, action })
}

/**
 * 批量操作资源（复制、移动、删除）
 * 
 * @param object|array resources 单个传文件object，多个用数组[obj1, obj2]
 * @param string favorite 操作类型，True代表添加收藏，False代表取消收藏
 * @param object extra 附加数据
 * @return Promise
 */
export const batchOperate = (resources, action, extra = {}) => {
  resources = Array.isArray(resources) ? resources : [resources]

  // 组装资源列表，需要区分是文件夹还是资源文件
  resources = resources.map(e => ({
    resourceId: e.id,
    resourceType: e?.type ? 'file' : 'folder'
  }))

  return http.post(`resource/operate`, { action, resources, ...extra })
}
