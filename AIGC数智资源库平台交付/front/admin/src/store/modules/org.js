import { defineStore } from 'pinia'
import { orderBy } from 'lodash'
import { useCacheRequest, convertToTree } from './cache'
import { transform } from '@/utils/transformer'

import useOrgApi from '@/api/org'

/**
 * 教师组织架构
 */
export const useTeacherGroupStore = defineStore('teacher-group', () => {
  const flatList = ref()
  const store = useCacheRequest(() => 
    useOrgApi().getTeacherGroups()
    .then(e => {
      flatList.value = e.data
      return convertToTree(flatList.value)
    })
  )
  return { ...store, flatList }
})

/**
 * 学生组织架构
 */
export const useStudentGroupStore = defineStore('student-group', () => {
  const flatList = ref()
  const store = useCacheRequest(() => 
    useOrgApi().getStudentGroups()
    .then(e => {
      flatList.value = e.data
      return convertToTree(flatList.value)
    })
  )
  return { ...store, flatList }
})

