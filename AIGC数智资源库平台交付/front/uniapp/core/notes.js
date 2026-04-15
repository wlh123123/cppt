import http from './http'

/**
 * 笔记接口
 */
export default function useNotesApi() {
  const path = '/course/front/notes'

  // 获取笔记
  const getList = (params, recycle = false) => {
    return http.get(recycle ? `${path}/recycle` : path, params)
  }

  const get = (id) => {
    return http.post(`${path}/${id}`)
  }

  const create = (data) => {
    return http.post(path, data)
  }

  const update = (id, data) => {
    return http.put(`${path}/${id}`, data)
  }

  // 恢复
  const restore = (id) => {
    const data = { noteIds: Array.isArray(id) ? id : [id] }
    return http.put(`${path}/restore`, data)
  }

  // 删除
  const remove = (id, hard = null) => {
    const data = { noteIds: Array.isArray(id) ? id : [id] }
    return http.delete(hard ? `${path}?hard=1` : path, data)
  }

  return { getList, get, create, update, restore, remove }
}
