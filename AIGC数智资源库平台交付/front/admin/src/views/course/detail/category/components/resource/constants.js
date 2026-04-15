import { PhEraser, PhArrowUUpRight, PhTrashSimple, PhGitFork } from '@phosphor-icons/vue'
import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
  createFileTypeColumn,
  // createSizeColumn
} from '@/composables'

// 预先记载文件类型
const filetype = await createFileTypeColumn('type', { noFilter: true })

// 表格字段
export const columns = [
  createColumn('drag', '序号', { width: 60 }, (_,__,rowIndex) => rowIndex+1),
  // createSelectColumn(),
  createColumn('name', `素材名称`, { minWidth: 300, ellipsis: true }),
  filetype,
  createColumn('must', '是否必学', { width: 90 }),
  // createColumn('knowledge', '关联知识点', { }),
  createColumn('action', '操作', { width: 60 }),
]
