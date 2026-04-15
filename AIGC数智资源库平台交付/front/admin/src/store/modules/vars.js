import { defineStore } from 'pinia'
import { useCacheRequest, convertToTree } from './cache'
import { transform } from '@/utils/transformer'
import { types, complexity, QuestionTypes, QuestionComplexity } from '@/types/question'

import { getRepositories } from '@/api/repository'
import { getLabels } from '@/api/label'
import { getCatalogs } from '@/api/catalog'
import { getFileTypes } from '@/api/common'

// 字段定义
export const cacheFields = {
  repository: {
    id: 'libraryId',
    name: 'libraryName',
  },
  label: {
    id: 'tagId',
    name: 'tagName',
    color: 'tagColor',
  },
  catalog: {
    id: 'catalogId',
    name: 'catalogName',
  }
}

// 通用配置
export const useVarsStore = defineStore('vars', () => {
  const question = { types, complexity }
  return { question, QuestionTypes, QuestionComplexity }
})

// 资源库仓库
export const useRepositoryStore = defineStore('repository', () => {
  return useCacheRequest(() => 
    getRepositories()
    .then(e => e?.data || [])
    .then(e => transform(e, cacheFields.repository))
  )
})

// 标签仓库
export const useLabelStore = defineStore('labels', () => {
  const flatList = ref()
  const store = useCacheRequest(() => {
    return getLabels()
    .then(e => (e?.data || []).filter(item => !Number(item?.delFlag)))
    .then(e => {
      flatList.value = transform(e, cacheFields.label)
      return convertToTree(flatList.value, 0)
    })
  })
  return { ...store, flatList }
})

// 编目仓库
export const useCatalogStore = defineStore('catalog', () => {
  return useCacheRequest(() => 
    getCatalogs()
    .then(e => e?.data || [])
    .then(e => transform(e, cacheFields.catalog))
  )
})

// 文件类型仓库
export const useFileTypeStore = defineStore('filetype', () => {
  return useCacheRequest(() => 
    getFileTypes()
    .then(e => e?.data || [])
    .then(e => {
      const types = {}
      const typesMap = {}
      const filter = []

      e.forEach(item => {
        // 表格筛选用
        filter.push({ label: item.name, value: item.code })
        // 展开每种文件后缀对应叫什么
        item?.extensions?.forEach(ext => {
          types[ext] = item.name
          typesMap[ext] = item.code
        })
      })

      return { types, filter, typesMap }
    })
  )
})
