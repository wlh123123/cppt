import useStandardApi from '../standard'

/**
 * 课程关联教师
 * 
 * @param int courseId 课程ID
 * @return Object
 */
export default function useCourseTeacherApi(courseId) {
  const api = useStandardApi(`/course/courses/${courseId}/teachers`)

  // 重写更新函数
  const update = (teachers) => {
    const data = {
      action: 'over',
      teacherIds: teachers.map(e => e.id),
      incharge: teachers.filter(e => e?.incharge).map(e => e.id),
    }
    return api.update(null, data)
  }

  return { getList: api.getList, update}
}
