import { AuditStatus, renderAutitStatus } from '@/types/auditStatus'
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
  createSelectColumn({ tab: 0 }),
  createColumn('name', '文件名', { minWidth: 300 }),

  createColumn('auditStatus', '审核状态', {
    width: 116, tab: 1,
    filter: {
      type: 'multiple',
      resetValue: [],
      list: [
        // { label: '全部', checkAll: true },
        ...AuditStatus.filter(e => [1,2].includes(e.value))
      ]
    },
    cell: (_, {row, rowIndex}) => renderAutitStatus(row.auditStatus)
  }),

  filetype,
  createSizeColumn(),

  // 待审批
  createTimeColumn('createTime', '上传时间', { width: 116, sorter: true, tab: 0 }),
  createUserColumn('createBy', '创建者', { width: 100, ellipsis: true, tab: 0, inlineHidden: true }),
  createColumn('action', '操作', { width: 116, tab: 0 }),

  // 审批历史
  createTimeColumn('auditTime', '审批时间', { width: 116, sorter: true, tab: 1}),
  createUserColumn('auditBy', '审核者', { width: 100, ellipsis: true, tab: 1 }),
]
