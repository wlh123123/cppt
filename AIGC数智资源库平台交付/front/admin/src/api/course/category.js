import useStandardApi from '../standard'

/**
 * 课程分类
 * 
 * @return Object
 */
export default function useCourseCategoryApi() {
  return useStandardApi(`/course/groups`, 'groupIds')
}
