import { cloneDeep, keyBy } from 'lodash'

/**
 * 公共变量缓存类
 * 
 * @param Function request 数据请求方法
 * @return { data:ref, isLoading:ref, isLoaded:ref, load:Function }
 */
export const useCacheRequest = (request) => {
  const data = ref()
  const isLoading = ref(false)
  const isLoaded = ref(false)

  let pendingPromise = null

  const load = async (force = false) => {
    // 如果已加载且不是强制刷新，直接返回
    if (isLoaded.value && !force) {
      return data.value
    }

    // 如果有正在进行的请求，返回同一个 Promise
    if (pendingPromise && !force) {
      return pendingPromise
    }

    isLoading.value = true

    // 创建新的 Promise 并缓存
    pendingPromise = new Promise(async (resolve, reject) => {
      try {
        data.value = await request()
        isLoaded.value = true
        resolve(data.value)
      } catch (error) {
        isLoaded.value = false
        reject(error)
      } finally {
        isLoading.value = false
        pendingPromise = null
      }
    })

    return pendingPromise
  }

  return { data, load, isLoading, isLoaded }
}

// 生成树结构
export const convertToTree = (list) => {
  // 先找出没有父级分类或父级分类不存在的作为顶部分类
  const clonedList = cloneDeep(list)
  const nodeMap = keyBy(clonedList, 'id')

  list = clonedList.map(node => {
    if (!nodeMap[node.parentId]) {
      node.parentId = 0
    }
    return node
  })

  // 生成树结构
  return arrayToTree(list, 0)
}

// 生成树结构
export const arrayToTree = (list, parentId = 0) => {
  return list
    .filter(item => item.parentId == parentId)
    .map(item => ({
      ...item,
      child: arrayToTree(list, item.id)
    }))
}

// 转成Tree，已舍弃
export const arrayToTreeEnhanced2 = (list, childKey = 'child', parentKey = 'parentId', idKey = 'id') => {
  const clonedList = cloneDeep(list)
  const nodeMap = keyBy(clonedList, 'id')

  const hasParent = (node) => {
    const parentId = node[parentKey]
    return (parentId && nodeMap[parentId]) ? parentId : null
  }

  clonedList.forEach(e => {
    const node = cloneDeep(e)
    const parentId = hasParent(node)
    // 如果父节点存在
    if (parentId) {
      const parent = nodeMap[parentId]
      parent[childKey] = parent[childKey] || []
      parent[childKey].push(node)
    }
  })

  return Object.values(nodeMap).filter(e => !hasParent(e))
}

