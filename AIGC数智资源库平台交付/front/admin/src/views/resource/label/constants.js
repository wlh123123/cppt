import { PhTrashSimple } from '@phosphor-icons/vue'
import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
  createUserColumn
} from '@/composables'

// 表格字段
export const columns = [
  createSelectColumn(),
  createColumn('name', 'label-title', { minWidth: 300 }),
  createColumn('resourceCount', '关联资源数', { width: 126, sorter: true }),
  createTimeColumn('updateTime', '最近修改', { width: 116, sorter: true }),
  createUserColumn('createBy', '创建者', { width: 100, ellipsis: true }),
]

// 更多操作：菜单
export const options = [
  { content: '删除', value: 'remove', prefixIcon: () => h(PhTrashSimple) }
]
