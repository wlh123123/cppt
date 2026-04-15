
// 生成数结构
export const convertToTree = (list, idKey = 'id', parentKey = 'parentId') => {
  // 使用 Map 建立索引
  const map = Object.fromEntries(list.map(e => [e[idKey], e]))

  // 先找出没有父级分类或父级分类不存在的作为顶部分类
  list = list.map(node => {
    if (!map[node[parentKey]]) {
      node[parentKey] = 0
    }
    return node
  })

  // 生成树结构
  const tree = arrayToTree(list, 0, idKey, parentKey)

  return { list, map, tree }
}

// 生成树结构
export const arrayToTree = (list, parentId = 0, idKey = 'id', parentKey = 'parentId') => {
  return list
    .filter(item => item[parentKey] == parentId)
    .map(item => ({
      ...item,
      children: arrayToTree(list, item[idKey], idKey, parentKey)
    }))
}
