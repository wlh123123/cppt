import useOrgApi from '@/api/org'

import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
} from '@/composables'

// 表格字段
export const columns = [
  createSelectColumn(),
  createColumn('keyword', '姓名', {
    // minWidth: 200,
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
  }, (e,row) => row.name),
  // createColumn('deptName', '专业', { }),
  createColumn('deptName', '所属组织', { }),
]

/**
 * 加载列表
 * 
 * @return Promise
 */
export const load = (params) => {
  return useOrgApi().getStudents(params).then(e => {
    let { total, page, items: rows } = e?.data
    return { total, page, rows }
  })
}
