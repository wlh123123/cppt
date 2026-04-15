import { PhArrowUUpRight, PhEraser, PhArchive, PhTag, PhBooks, PhDownload, PhFadersHorizontal, PhCopySimple, PhTrashSimple } from '@phosphor-icons/vue'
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

// 批量操作更多菜单
export const batchOptions = [
  { content: '批量设置标签', value: 'setLabel', prefixIcon: () => h(PhTag) },
  { content: '批量设置编目', value: 'setCatalog', prefixIcon: () => h(PhBooks), divider: true },
  // { content: '批量移动到', value: 'move', prefixIcon: () => h(PhArrowUUpRight) },
  // { content: '批量复制到', value: 'copy', prefixIcon: () => h(PhCopySimple), divider: true },
  { content: '批量归档', value: 'archive', prefixIcon: () => h(PhArchive) },
  // { content: '批量权限管理', value: 'permission', prefixIcon: () => h(PhFadersHorizontal), divider: true },
  { content: '批量删除', value: 'remove', prefixIcon: () => h(PhTrashSimple), theme: 'error' }
]

// 文件操作更多菜单
export const moreOptions = [
  { content: '重命名', value: 'rename', prefixIcon: () => h(PhEraser) },
  { content: '移动到', value: 'move', prefixIcon: () => h(PhArrowUUpRight) },
  { content: '复制到', value: 'copy', prefixIcon: () => h(PhCopySimple), divider: true },
  { content: '归档', value: 'archive', prefixIcon: () => h(PhArchive) },
  // { content: '权限管理', value: 'permission', prefixIcon: () => h(PhFadersHorizontal), divider: true },
  { content: '删除', value: 'remove', prefixIcon: () => h(PhTrashSimple), theme: 'error' }
]

// 文件夹操作更多菜单
export const folderOptions = moreOptions.filter(e => {
  return ['rename', 'move', 'copy', 'remove'].includes(e.value)
})

// 批量导出
export const useMenuOptions = () => {
  return {
    batch: batchOptions,
    more: moreOptions,
    folder: folderOptions
  }
}
