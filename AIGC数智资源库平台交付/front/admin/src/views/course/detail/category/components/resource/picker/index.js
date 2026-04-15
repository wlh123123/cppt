import { getResourceItems } from '@/api/repository'
import { transform } from '@/utils/transformer'

import {
  createSelectColumn,
  createColumn,
  createSizeColumn,
  createTimeColumn,
} from '@/composables'

// 表格字段
export const columns = [
  createSelectColumn({ checkProps: ({row}) => ({disabled: 'folder' == row?.itemType || row?.selected }) }),
  // createColumn('name', '文件', { ellipsis: true }),
  createColumn('keyword', '文件', {
    minWidth: 200,
    ellipsis: true,
    filter: {
      type: 'input',
      resetValue: '',
      confirmEvents: ['onEnter'],
      props: {
        placeholder: '请输入关键词搜索',
      },
      showConfirmAndReset: true,
    },
  }),
  createSizeColumn(),
  createTimeColumn('updateTime', '最近修改', { width: 116, sorter: true }),
]

// 字段映射
const fields = {
  id: 'itemId',
  name: 'itemName',
  type: 'fileType',
  
  fileSize: 'fileSize',
  createBy: 'createBy',
  updateTime: 'updateTime',
}

/**
 * 加载列表
 * 
 * @return Promise
 */
export const load = (repository, params, selectedIds) => {
  return getResourceItems(repository, params).then(e => {
    let { total, page, items: rows } = e?.data
    rows = transform(rows || [], fields).map((e,index) => Object.assign(e, { rowKey: index, selected: selectedIds?.includes(e.id) }))
    return { total, page, rows }
  })
}
