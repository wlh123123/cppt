import useHomeworkApi from '@/api/homework'
import { transform } from '@/utils/transformer'

import {
  createSelectColumn,
  createColumn,
  createSizeColumn,
  createTimeColumn,
} from '@/composables'

// 表格字段
export const columns = [
  createSelectColumn(),
  createColumn('name', '作业名称', { ellipsis: true }),
  createColumn('questionCount', '题目数量', { width: 116 }),
  createColumn('totalScore', '总分', { width: 60 }),
  // createTimeColumn('updateTime', '最近修改', { width: 116, sorter: true }),
]

// 字段映射
const fields = {
  id: 'homeworkId',
  name: 'homeworkTitle',

  // createBy: 'create_by',
  // updateTime: 'update_time',
}

/**
 * 加载列表
 * 
 * @return Promise
 */
export const load = (id, params) => {
  return useHomeworkApi().getList(params).then(e => {
    // // @todo 需要分页返回
    // return transform(e?.data || [], fields)
    
    let { total, page, items: rows } = e?.data
    rows = transform(rows || [], fields)
    return { total, page, rows }
  })
}
