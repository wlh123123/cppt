import { PhEraser, PhArrowUUpRight, PhTrashSimple, PhGitFork } from '@phosphor-icons/vue'
import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
} from '@/composables'

// 表格字段
export const columns = [
  createColumn('drag', '序号', { width: 60 }, (_,__,rowIndex) => rowIndex+1),
  // createSelectColumn(),
  createColumn('name', '作业名称', { minWidth: 300, ellipsis: true }),
  createColumn('groups', '布置对象', { width: 200 }),
  createColumn('must', '是否必学', { width: 90 }),
  // createColumn('knowledge', '关联知识点', { }),
  createColumn('action', '操作', { width: 60 }),
]
