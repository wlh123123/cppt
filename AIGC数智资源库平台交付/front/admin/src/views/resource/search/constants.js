import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
  createFileTypeColumn,
  createSizeColumn
} from '@/composables'

// 预先记载文件类型
// const filetype = await createFileTypeColumn('type')

// 表格字段
export const columns = [
  // createSelectColumn(),
  createColumn('name', '文件名', { minWidth: 300 }),
  // createColumn('label', '文件标签'),
  
  // filetype,
  createSizeColumn(),

  createTimeColumn('updateTime', '最近修改', { width: 116, sorter: true }),
  // createColumn('createBy', '创建者'),
  // createColumn('downloadCount', '被引量', { sorter: true }),
  createColumn('downloadCount', '下载量', { width: 116, sorter: true }),
]
