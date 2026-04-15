import http, { abortable } from './http'

/**
 * 笔记接口
 */
export const useCommentsApi = () => {
  let singleRequest
  const path = '/course/front/comments'

  // 获取笔记
  const getList = (params) => {
    singleRequest = abortable(singleRequest)
    return http.get(path, { params, silent: params?.courseId }, { signal: singleRequest?.signal })
  }

  // 创建
  const create = (data) => {
    return http.post(path, data)
  }

  // 删除
  const remove = (id) => {
    const data = { commentIds: Array.isArray(id) ? id : [id] }
    return http.delete(path, { data })
  }

  return { getList, create, remove }
}
