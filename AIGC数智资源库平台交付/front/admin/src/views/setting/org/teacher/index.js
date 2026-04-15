import { PhChalkboardTeacher } from '@phosphor-icons/vue'
import useOrgApi from '@/api/org'

import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
  createAvatarColumn
} from '@/composables'

// 表格字段
export const columns = [
  createAvatarColumn('headUrl', '头像', { width: 100, icon: PhChalkboardTeacher }),
  createColumn('name', '姓名', { }),
  // createColumn('deptName', '学院', { }),
  // createColumn('deptName', '专业群', { }),
  // createColumn('deptName', '专业', { }),
  createColumn('deptName', '所属组织', { }),
]

/**
 * 加载学生列表
 * 
 * @return Promise
 */
export const load = (params) => {
  return useOrgApi().getTeachers(params).then(e => {
    let { total, page, items: rows } = e?.data
    return { total, page, rows }
  })
}
