import { storeToRefs } from 'pinia'
import { useFileTypeStore } from '@/store'
import { useDateFormat } from '@vueuse/core'
import { formatFileSize, formatFileType } from '@/utils/filters'
import SAvatar from '@/components/SAvatar.vue'

/**
 * 新建字段，同<s-table :columns="[isTimeColumn(),]">
 * 
 * @param string colKey
 * @param string title
 * @param bool sorter 是否排序
 * return object
 */
export const createColumn = (colKey, title, options = {}, func = null) => ({
  colKey,
  title,
  cell: func instanceof Function ? ((_, {row, rowIndex}) => func(row[colKey], row, rowIndex)): null,
  ...options
})

// 选择框字段
export const createSelectColumn = (options) => 
createColumn('row-select', null, { type: 'multiple', width: 30, ...options })

// 操作用户
export const createUserColumn = (colKey, title, options = {}) => ({
  colKey,
  title,
  cell: (_, {row, rowIndex}) => h(SAvatar, {user: row[colKey]}),
  align: 'center',
  ...options
})
// 头像
export const createAvatarColumn = (colKey, title, options = {}) => ({
  colKey,
  title,
  cell: (_, {row, rowIndex}) => h(SAvatar, {avatar: row[colKey], icon: options?.icon }),
  align: 'center',
  ...options
})

/**
 * 时间字段
 * 
 * @param string colKey
 * @param string title
 * @param bool sorter 是否排序
 * return object
 */
export const createTimeColumn = (colKey, title, options = {}) => {
  return createColumn(colKey, title, { sorter: true, ...options }, time => time ? toValue(useDateFormat(time, 'YYYY/MM/DD')) : '-')
}

// 文件大小字段
export const createSizeColumn = (options = {}) => {
  const { colKey = 'fileSize', title = '文件大小', width = 116 } = options
  return createColumn(colKey, title, { sorter: true, width,  ...options }, formatFileSize)
}

// 文件类型字段
export const createFileTypeColumn = async(colKey = 'fileType', options = {}) => {

  // 加载文件类型
  const store = useFileTypeStore()
  const { data } = storeToRefs(store)
  await store.load()
  const { types, filter } = toValue(data)

  // 这里固定用fileType是因为接口参数过滤需要
  return createColumn('fileType', '文件类型', {
    filter: options.noFilter ? null : {
      type: 'multiple',
      resetValue: [],
      list: [
        // { label: '全部', checkAll: true },
        ...filter,
      ]
    },
    sorter: false,
    width: 116,
    ...options
  }, (ext, row) => {
    // 这里会优先按colKey先获取后缀名
    ext = row.hasOwnProperty(colKey) ? row[colKey] : ext
    // @doggy 兼容新接口
    ext = ext?.replace('.', '')
    return types.hasOwnProperty(ext) ? (types[ext] || '未知类型') : '文件夹'
  })
}
