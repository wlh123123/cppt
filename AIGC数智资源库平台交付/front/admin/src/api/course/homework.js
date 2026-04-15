import http from '../http'
import useStandardApi from '../standard'

/**
 * 课程目录的关联作业
 * 
 * @param int courseId 课程ID
 * @param int categoryId 课程目录
 * @return Object
 */
export default function useCourseHomeworkApi(courseId, categoryId) {
  const url = `/course/courses/${courseId}/categories/${categoryId}`

  // 作业接口
  const api = useStandardApi(`${url}/homeworks`, 'homeworkIds')

  /**
   * 更改排序
   * 
   * @param array relationIds
   * @return Promise
   */
  api.sort = (relationIds) => {
    return http.put(`${url}/homeworks/sort`, { relationIds })
  }

  /**
   * 获取目录作业设置
   * 
   * @param int courseId 课程ID
   * @param int categoryId 课程目录
   * @return Promise
   */
  api.getSetting = () => {
    return http.get(`${url}/settings`)
  }

  /**
   * 保存目录作业设置
   * 
   * @param object data 设置数据
   * @return Promise
   */
  api.setSetting = (data) => {
    return http.put(`${url}/settings`, data)
  }

  // 返回
  return api
}
