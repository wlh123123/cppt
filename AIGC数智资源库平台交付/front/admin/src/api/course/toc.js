import useStandardApi from '../standard'

/**
 * 课程目录
 * 
 * @param int courseId 课程ID
 * @return Object
 */
export default function useCourseCategoryApi(courseId) {
  return useStandardApi(`/course/courses/${courseId}/categories`, 'categoryIds')
}
