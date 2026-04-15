import { convertToTree } from '@/utils/tree'
import { useUserStore } from '@/store/user'
import http from './http'

const path = '/course/visitor'

/**
 * 获取课程列表
 * 
 * return Promise
 */
export const getCourseList = (params) => {
  return http.get(`${path}/courses`, params)
}

/**
 * 获取课程分类
 * 
 * return Promise
 */
export const getCourseCategories = (courseType) => {
  return http.get(`${path}/groups`, { courseType }).then(e => convertToTree(e?.data || [], 'groupId')?.tree)
}

/**
 * 获取热门课程
 * 
 * return Promise
 */
export const getHotCourseList = (courseType, size = 8) => {
  const params = { courseType, size, /*兼容接口万一未处理的情况*/pageSize: size, page: 1 }
  return http.get(`${path}/courses`, params,  { silent: true })
}

/**
 * 获取课程详情
 */
export const getCourseDetail = (courseId) => {
  return http.get(`${path}/courses/${courseId}`)
}

/**
 * 获取课程教师团队
 */
export const getCourseTeachers = (courseId) => {
  return http.get(`${path}/courses/${courseId}/teachers`).then(e => {
    return (e?.data || []).sort((a, b) => b.isIncharge - a.isIncharge)
  })
}

// 格式化数据，判断文件类型
const video = ['mp4', 'webm', 'ogg', 'ogv' , 'avi', 'mov', 'wmv', /*'flv'*/]

/**
 * 获取课程目录
 */
export const getCourseToc = (courseId) => {
  return http.get(`${path}/courses/${courseId}/categories`).then(async e => {
    const list = e?.data || []
    for (const item of list) {
      item.resources = await getCourseTocResource(courseId, item.id)
      item.resources = item.resources?.map(res => {
        res.isVideo = video.includes(res.fileType.replace('.', '').toLowerCase())
        return res
      })
      // 作业列表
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
  return http.get(`${path}/courses/${courseId}/categories/${tocId}/resources`).then(e => e?.data?.items || [])
}

/**
 * 获取课程目录的作业
 */
export const getCourseTocHomework = (courseId, tocId) => {
  return http.get(`${path}/courses/${courseId}/categories/${tocId}/homeworks`).then(e => e?.data?.items || [])
}
