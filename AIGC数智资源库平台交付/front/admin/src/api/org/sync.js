import http from '../http'

export default function useOrgSyncApi() {
  /**
   * 同步组织数据
   * 
   * @return Promise
   */ 
  const update = (type = 'all') => {
    return http.post(`/org/update/${type}`)
  }

  // 同步学生
  const updateStudent = () => update('students')
  // 同步教师
  const updateTeacher = () => update('teachers')
  // 同步学生组织
  const updateStudentOrg = () => update('students/structure')
  // 同步教师组织
  const updateTeacherOrg = () => update('teachers/structure')

  return { update, updateStudent, updateStudentOrg, updateTeacher, updateTeacherOrg }
}
