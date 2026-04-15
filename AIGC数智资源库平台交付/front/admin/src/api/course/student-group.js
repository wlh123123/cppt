import useStandardApi from '../standard'

/**
 * 课程学生分组
 * 
 * @param int courseId 课程ID
 * @return Object
 */
export default function useCourseStudentGroupApi(courseId) {
  return useStandardApi(`/course/courses/${courseId}/groups`, 'groupIds')
}
