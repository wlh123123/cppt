import { PhTrashSimple, PhDotsSixVertical } from '@phosphor-icons/vue'
import { CatalogAttrTypes, CatalogAttrTypesObj } from '@/types/catalog'
import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
  createUserColumn
} from '@/composables'

// 表格字段
export const columns = [
  createSelectColumn(),
  createColumn('name', '编目名称', { minWidth: 300 }),
  // createColumn('attr', '属性？'),
  createColumn('resourceCount', '关联资源数', { width: 126, sorter: true }),
  createTimeColumn('updateTime', '最近修改', { width: 116, sorter: true }),
  createUserColumn('createBy', '创建者', { width: 100, ellipsis: true }),
]

// 属性表格列表
export const attrColumns = [
  createColumn('drag', '', { cell: (h) => h(PhDotsSixVertical), width: 20 }),
  createColumn('attributeName', '属性名称', { ellipsis: true }),
  createColumn('attributeType', '类型', { width: 60 }, (e) => CatalogAttrTypesObj[e].label),
  createColumn('action', '操作', { width: 80 }),
]

// 更多操作：菜单
export const options = [
  { content: '删除', value: 'remove', prefixIcon: () => h(PhTrashSimple) }
]
