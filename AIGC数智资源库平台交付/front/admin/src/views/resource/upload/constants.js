import { PhTrashSimple } from '@phosphor-icons/vue'
import { AuditStatus, renderAutitStatus } from '@/types/auditStatus'
import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
  createFileTypeColumn,
  createSizeColumn
} from '@/composables'

// 预先记载文件类型
const filetype = await createFileTypeColumn('type')

// 表格字段
export const columns = [
  createSelectColumn({ tab: 0, inlineHidden: true }),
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
  createTimeColumn('createTime', '上传时间', { width: 116, sorter: true, tab: 0 }),
  createTimeColumn('auditTime', '审批时间', { width: 116, sorter: true, tab: 1 }),
]

// 更多操作：菜单
export const options = [
  { content: '删除', value: 'remove', prefixIcon: () => h(PhTrashSimple) }
]

