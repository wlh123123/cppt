import { PhEraser, PhArrowUUpRight, PhTrashSimple } from '@phosphor-icons/vue'
import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
} from '@/composables'

// 表格字段
export const columns = [
  // createSelectColumn(),
  createColumn('name', '作业名称', { ellipsis: true }),
  createColumn('catalogPath', '关联章节', { ellipsis: true }),
  createColumn('submittedCount', '提交数量', { width: 116 }),
  createTimeColumn('lastSubmitTime', '最近提交', { width: 116, sorter: true }),
  createColumn('action', '操作', { width: 90, align: 'center' }),
]

// 批阅状态
const statuses = {0: '待批阅', 1: '批阅中', 2: '已批阅'}

// 表格字段
export const submissionColumns = [
  // createSelectColumn(),
  createColumn('name', '姓名', {}),
  createColumn('score', '成绩'),
  createColumn('reviewStatus', '状态', { width: 90 }, (e,row) => statuses[e]),
  createTimeColumn('lastSubmitTime', '提交时间', { width: 116, sorter: true }),
  createTimeColumn('reviewTime', '批阅时间', { width: 116, sorter: true }),
  createColumn('action', '操作', { width: 90, align: 'center' }),
]
