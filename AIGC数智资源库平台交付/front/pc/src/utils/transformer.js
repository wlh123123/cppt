// 创建特定的转换器
/*
const map = {
  id: 'libraryId',
  code: 'libraryCode',
  name: 'libraryName',
}
const list = [
  {libraryId: 1, libraryCode: 'a', libraryName: 'aaaa'},
  {libraryId: 2, libraryCode: 'b', libraryName: 'bbb'},
]
根据这两个格式写一个函数返回下面格式
[
  {id: 1, code: 'a', name: 'aaaa'},
  {id: 2, code: 'b', name: 'bbb'},
]
*/
export function transform(list, map, options = {}) {
  const { defaultValue = null, strict = false, children = false } = options
  
  return list.map(item => {
    const newItem = Object.assign({}, item)
    for (const [newKey, oldKey] of Object.entries(map)) {
      if (item.hasOwnProperty(oldKey)) {
        delete newItem[oldKey]
        newItem[newKey] = item[oldKey]
      } else if (strict) {
        throw new Error(`Missing field: ${oldKey}`)
      } else if (!item.hasOwnProperty(newKey)) {
        newItem[newKey] = defaultValue
      }

      // 子元素
      // @todo 这里是有点问题的，服务端返回的是child
      if (children && item.hasOwnProperty('children') && Array.isArray(item.children)) {
        newItem[children] = transform(item.children, map, options)
      }
    }
    return newItem
  })
}

// 创建反向转换器
// 效果跟createTransformer相反
export function reverseTransform(item, map, options = {}) {
  // Object的key和value互换
  const reverseMap = Object.fromEntries(Object.entries(map).map(([key, value]) => [value, key]))

  const result = transform([item], reverseMap, options)
  return result[0]
}
