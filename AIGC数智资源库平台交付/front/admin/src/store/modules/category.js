import { defineStore } from 'pinia'
import { orderBy } from 'lodash'
import { useCacheRequest, convertToTree } from './cache'
import { transform, reverseTransform } from '@/utils/transformer'

import useHomeworkCategoryApi from '@/api/homework/category'
import useQuestionCategoryApi from '@/api/question/category'
import useCourseCategoryApi from '@/api/course/category'
import useCourseTocApi from '@/api/course/toc'

// 字段定义
export const GroupFields = {
  id: 'groupId',
  name: 'groupName'
}

// 字段定义
export const CategoryFields = {
  id: 'categoryId',
  name: 'categoryName'
}

/**
 * 分类固定格式
 * 
 * @param object api
 * @param mixed params 获取列表可带参
 * @retrun object
 */
const useCategoryStore = (api, fields = CategoryFields, params = null) => {
  const list = ref()
  const store = useCacheRequest(() => 
    api.getList(params)
    .then(e => orderBy(e?.data || [], ['sortOrder'], ['asc']))
    .then(e => {
      list.value = transform(e, fields)
      return convertToTree(list.value)
    })
  )

  const gernerateData = (data) => reverseTransform(Object.assign(params||{}, data), fields)

  const { remove } = api
  const create = (data) => api.create(gernerateData(data))
  const update = (groupId, data) => api.update(groupId, gernerateData(data))

  return { ...store, list, create, update, remove }
}

/**
 * 课程分类
 */
const getCourseCategoryStore = (courseType = null) => defineStore(`course-group-${courseType??'default'}`, () => {
  const api = useCourseCategoryApi()
  return useCategoryStore(api, GroupFields, { courseType })
})
// 课程分类
export const useCourseCategoryStore = getCourseCategoryStore()
// 微课分类
export const useLessonCategoryStore = getCourseCategoryStore(1)

/**
 * 课程目录
 */
export const useCourseTocStore = (courseId) => defineStore(`course-group-${courseId}`, () => {
  const api = useCourseTocApi(courseId)
  return useCategoryStore(api)
})

/**
 * 习题分组
 */
export const useQuestionCategoryStore = defineStore('question-group', () => {
  const api = useQuestionCategoryApi()
  return useCategoryStore(api)
})

/**
 * 作业分组
 */
export const useHomeworkCategoryStore = defineStore('homework-group', () => {
  const api = useHomeworkCategoryApi()
  return useCategoryStore(api)
})
