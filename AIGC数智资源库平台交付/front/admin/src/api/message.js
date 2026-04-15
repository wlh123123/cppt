import http from './http'

/**
 * 站内信
 */
export default function useMessageApi() {
  const url = '/system/messages'

  /**
   * 获取列表
   * 
   * @param array params
   * @return Promise
   */
  const load = (params) => {
    return http.get(url, { params })
  }

  /**
   * 批量操作
   * 
   * @param string action READ、DELETE
   * @param int|array id
   * @return Promise
   */
  const update = (action, id) => {
    const formData = { action, receiveIds: Array.isArray(id) ? id : (id ? [id] : []) }
    return http.post(`${url}/operations`, formData)
  }

  /**
   *  获取统计数量
   */
  const unread = () => {
    return http.get(`${url}/unreadcount`).then(e => e.data?.unreadCount ?? 0)
  }

  // 返回可操作函数
  return { load, update, unread }
}