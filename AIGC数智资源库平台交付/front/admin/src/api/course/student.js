import http from '../http'

/**
 * 课程学生分组
 * 
 * @param int courseId 课程ID
 * @return Object
 */
export default function useCourseStudentApi(courseId) {
  const key = 'studentIds'
  const url = `/course/courses/${courseId}`

  /**
   * 查询列表
   * 
   * @param mixed params 条件参数
   * @return Promise
   */ 
  const getList = (params = {}) => {
    return http.get(`${url}/students`, { params })
  }

  /**
   * 添加
   * 
   * @param int|array id
   * @return Promise
   */
  const create = (groupId, id) =>  {
    const data = { [key]: Array.isArray(id) ? id : [id] }
    return http.put(`${url}/groups/${groupId}/students`, data)
  }

  /**
   * 移动
   * 
   * @param int|array id
   * @return Promise
   */
  const move = (sourceGroupId, targetGroupId, id) => {
    const data = {
      sourceGroupId,
      targetGroupId,
      [key]: Array.isArray(id) ? id : [id] }

    return http.post(`${url}/students/move`, data)
  }

  /**
   * 删除
   * 
   * @param int|array id
   * @return Promise
   */
  const remove = (groupId, id) => {
    const data = { [key]: Array.isArray(id) ? id : [id] }
    return http.delete(`${url}/groups/${groupId}/students`, { data })
  }

  // 返回
  return { getList, create, move, remove }
}
