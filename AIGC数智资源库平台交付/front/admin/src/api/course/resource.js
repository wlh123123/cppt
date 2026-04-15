import http from '../http'
import useStandardApi from '../standard'

/**
 * 课程目录的关联资源
 * 
 * @param int courseId 课程ID
 * @param int categoryId 课程目录
 * @return Object
 */
export default function useCourseResourceApi(courseId, categoryId) {
  const url = `/course/courses/${courseId}/categories/${categoryId}`

  // 资源接口
  const api = useStandardApi(`${url}/resources`, 'resourceIds')

  /**
   * 更改排序
   * 
   * @param array relationIds
   * @return Promise
   */
  api.sort = (relationIds) => {
    return http.put(`${url}/resources/sort`, { relationIds })
  }

  return api
}
