import http, { abortable } from './http'

/**
 * 笔记接口
 */
export const useNotesApi = () => {
  let singleRequest
  const path = '/course/front/notes'

  // 获取笔记
  const getList = (params, recycle = false) => {
    singleRequest = abortable(singleRequest)
    return http.get(recycle ? `${path}/recycle` : path, { params, silent: params?.courseId }, { signal: singleRequest?.signal })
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
    return http.delete(path, { data, params: { hard } })
  }

  return { getList, get, create, update, restore, remove }
}

// 左边菜单
export const menus = [
  { title: '课堂笔记', key: null },
  { title: '个人笔记', key: 'personal' },
  { title: '公开笔记', key: 'public' },
  { title: '回收站', key: 'trash' },
]

// 表单表头
export const columns = [
  {
    title: '名称',
    dataIndex: 'content',
    // ellipsis: true,
  },
  {
    title: '最近修改',
    dataIndex: 'createTime',
    width: 180,
    sorter: true,
  },
]
