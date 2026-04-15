import { convertToTree } from '@/utils/tree'
import { useUserStore } from '@/store'
import http, { abortable } from './http'

// 游客和登录用户分开两个接口
// const path = computed(() => useUserStore().userInfo ? '/course/front' : '/course/visitor')
const path = '/course/visitor'

let singleRequest

/**
 * 获取课程列表
 * 
 * return Promise
 */
export const getCourseList = (params) => {
  singleRequest = abortable(singleRequest)
  return http.get(`${toValue(path)}/courses`, { params }, {
    signal: singleRequest?.signal
  })
}

/**
 * 获取课程分类
 * 
 * return Promise
 */
export const getCourseCategories = (courseType) => {
  const params = { courseType }
  return http.get(`${toValue(path)}/groups`, { params }).then(e => convertToTree(e?.data || [], 'groupId')?.tree)
}

/**
 * 获取热门课程
 * 
 * return Promise
 */
export const getHotCourseList = (courseType, size = 8) => {
  const params = { courseType, size, /*兼容接口万一未处理的情况*/pageSize: size, page: 1 }
  return http.get(`${toValue(path)}/courses/by-recommend`, { params/*, silent: true*/ })
}

/**
 * 获取推荐课程
 * 
 * return Promise
 */
export const getRecommendCourseList = (params) => {
  // const params = { courseType, size, /*兼容接口万一未处理的情况*/pageSize: size, page: 1 }
  return http.get(`${toValue(path)}/courses/by-recommend`, { params/*, silent: true*/ })
}

/**
 * 获取课程详情
 */
export const getCourseDetail = (courseId) => {
  return http.get(`${toValue(path)}/courses/${courseId}`)
}

/**
 * 获取课程教师团队
 */
export const getCourseTeachers = (courseId) => {
  return http.get(`${toValue(path)}/courses/${courseId}/teachers`).then(e => {
    return (e?.data || []).sort((a, b) => b.isIncharge - a.isIncharge)
  })
}

/**
 * 获取课程目录
 */
export const getCourseToc = (courseId) => {
  return http.get(`${toValue(path)}/courses/${courseId}/categories`).then(async e => {
    const list = e?.data || []
    for (const item of list) {
      item.resources = await getCourseTocResource(courseId, item.id)
      // if (useUserStore().isStudent) {
        item.homeworks = await getCourseTocHomework(courseId, item.id)
      // }
    }
    return convertToTree(list)
  })
}

/**
 * 获取课程目录的资源
 */
export const getCourseTocResource = (courseId, tocId) => {
  return http.get(`${toValue(path)}/courses/${courseId}/categories/${tocId}/resources`).then(e => e?.data?.items || [])
}

/**
 * 获取课程目录的作业
 */
export const getCourseTocHomework = (courseId, tocId) => {
  return http.get(`${toValue(path)}/courses/${courseId}/categories/${tocId}/homeworks`).then(e => e?.data?.items || [])
}
