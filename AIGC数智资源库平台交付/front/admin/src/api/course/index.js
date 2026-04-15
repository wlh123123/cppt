import http from '../http'
import useStandardApi from '../standard'

/**
 * 课程管理
 * 
 * @return Object
 */
export default function useCourseApi() {
  const api = useStandardApi(`/course/courses`, 'courseIds')

  /**
   * 移动分组
   * 
   * @param int targetCategoryId 目标分组
   * @pram int|array id
   * @return Promise
   */
  api.move = (targetCategoryId, id) => {
    const data = { targetCategoryId, courseIds: Array.isArray(id) ? id : [id] }
    return http.post(`/course/courses/move`, data)
  }

  /**
   * 创建课程子版本
   * 
   * @return Promise
   */
  api.newVersion = (courseId, data) => {
    return http.post(`/course/courses/${courseId}/versions`, data)
  }

  return api
}
