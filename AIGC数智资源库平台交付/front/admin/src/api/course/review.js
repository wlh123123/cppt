import http from '../http'

/**
 * 课程作业管理
 * 
 * @param int courseId 课程ID
 * @return Object
 */
export default function useCourseHomeworkApi(courseId) {
  /**
   * 课程作业列表
   * 
   * @param object params
   * @return Promise
   */
  const getList = (params) => {
    return http.get(`/course/courses/${courseId}/homeworks/overview`, { params })
  }

  /**
   * 获取作业的提交列表
   * 
   * @param int homeworkId
   * @param object params
   * @return Promise
   */
  const reviews = (homeworkId, params) => {
    const groupId = params?.groupId || 0
    return http.get(`/course/courses/${courseId}/homeworks/${homeworkId}/groups/${groupId}/review/by-student`, { params })
  }

  /**
   * 获取提交详情
   * 
   * @param int submissionId
   * @return Promise
   */
  const review = (submissionId) => {
    return http.get(`/course/submissions/${submissionId}`)
  }

  /**
   * 按学生批阅（整份作业）
   * 
   * @param int submissionId
   * @param object params
   * @return Promise
   */
  const reviewByStudent = (submissionId, data) => {
    return http.post(`/course/submissions/${submissionId}/review`, toValue(data))
  }

  // 返回
  return { getList, reviews, review, reviewByStudent }
}
