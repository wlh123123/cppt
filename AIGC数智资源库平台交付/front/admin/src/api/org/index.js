import http from '../http'

export default function useOrgApi() {
  /**
   * 查询教师组织架构
   * 
   * @return Promise
   */ 
  const getTeacherGroups = () => {
    return http.get('/org/teachers/categories')
  }


  /**
   * 查询教师列表
   * 
   * @return Promise
   */ 
  const getTeachers = (params) => {
    return http.get('/org/teachers', { params })
  }

  /**
   * 查询学生组织架构
   * 
   * @return Promise
   */ 
  const getStudentGroups = () => {
    return http.get('/org/students/categories')
  }

  /**
   * 查询学生列表
   * 
   * @return Promise
   */ 
  function getStudents(params) {
    return http.get('/org/students', { params })
  }

  // /**
  //  * 查询课程分类
  //  * 
  //  * @deprecated 已弃用
  //  * @return Promise
  //  */ 
  // const getCourseGroups = () => {
  //   return http.get('/org/courses')
  // }

  // /**
  //  * 查询班级
  //  * 
  //  * @deprecated 已弃用
  //  * @return Promise
  //  */ 
  // const getClasses = () => {
  //   return http.get('/org/classes')
  // }

  return { getTeacherGroups, getTeachers, getStudentGroups, getStudents }
}
