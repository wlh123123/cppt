import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
  createFileTypeColumn,
  createSizeColumn,
  createUserColumn
} from '@/composables'

// 预先记载文件类型
const filetype = await createFileTypeColumn('type')

// 表格字段
export const columns = [
  createSelectColumn(),
  createColumn('name', '文件名', { minWidth: 300 }),
  filetype,
  createSizeColumn(),
  createTimeColumn('updateTime', '最近修改', { width: 116, sorter: true }),
  createUserColumn('createBy', '创建者', { width: 100, ellipsis: true }),
]
