// 数据格式化方法

// 日期格式化
import dayjs from 'dayjs'
export const formatDate = (date, format = 'YYYY/MM/DD') => {
  if (!date) return '-'
  return dayjs(date).format(format)
}

// 文件大小
export const formatFileSize = (bytes, decimals = 2) => {
  if (isNaN(bytes) || !bytes) return '-'
  if (bytes === 0) return '0 Bytes'
  const k = 1024
  const dm = decimals < 0 ? 0 : decimals
  const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB', 'PB', 'EB', 'ZB', 'YB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(dm)) + ' ' + sizes[i]
}

// 文件类型
export const formatFileType = (ext, options) => {
  return options.hasOwnProperty(ext) ? options[ext] : '未知文件'
}

// /**
//  * 创建特定的转换器
//  * const map = {
//  *   id: 'categoryId',
//  *   name: 'categoryName',
//  * }
//  * const list = [
//  *   {categoryId: 1, categoryName: 'aaaa'},
//  *   {categoryId: 2, categoryName: 'bbb'},
//  * ]
//  * 根据这两个格式写一个函数返回下面格式
//  * [
//  *   {id: 1, name: 'aaaa'},
//  *   {id: 2, name: 'bbb'},
//  * ]
// */
// export function formatKey(list, map, options = {}) {
//   const { defaultValue = null, strict = false, children = false } = options
  
//   return list.map(item => {
//     const newItem = Object.assign({}, item)
//     for (const [newKey, oldKey] of Object.entries(map)) {
//       if (item.hasOwnProperty(oldKey)) {
//         delete newItem[oldKey]
//         newItem[newKey] = item[oldKey]
//       } else if (strict) {
//         throw new Error(`Missing field: ${oldKey}`)
//       } else if (!item.hasOwnProperty(newKey)) {
//         newItem[newKey] = defaultValue
//       }

//       // 子元素
//       // @todo 这里是有点问题的，服务端返回的是child
//       if (children && item.hasOwnProperty('children') && Array.isArray(item.children)) {
//         newItem[children] = formatKey(item.children, map, options)
//       }
//     }
//     return newItem
//   })
// }