import { PhEraser, PhArrowLineRight, PhArrowUUpRight, PhTrashSimple, PhGitFork } from '@phosphor-icons/vue'
import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
} from '@/composables'

// 表格字段
export const columns = [
  createSelectColumn(),
  createColumn('name', '姓名', { minWidth: 300 }),
  // createColumn('deptName', '专业', { }),
  createColumn('className', '所属组织', { }),
  createColumn('group', '所在分组', { }),
  createTimeColumn('joinTime', '最近修改', { width: 116, sorter: true }),
]

// 更多操作：菜单
export const options = [
  { content: '移动到', value: 'move', prefixIcon: () => h(PhArrowUUpRight) },
  { content: '删除', value: 'remove', theme: 'error', prefixIcon: () => h(PhTrashSimple) }
]

// 更多操作：分组菜单
export const groupOptions = [
  { content: '重命名', value: 'rename', prefixIcon: () => h(PhEraser) },
  { content: '删除分组', value: 'remove', theme: 'error', prefixIcon: () => h(PhTrashSimple) }
]
