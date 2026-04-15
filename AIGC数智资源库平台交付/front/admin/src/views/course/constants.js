import { PhGitFork, PhArrowUUpRight, PhTrashSimple } from '@phosphor-icons/vue'
import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
  createUserColumn
} from '@/composables'
import { CourseStatus, renderCourseStatus } from '@/types/courseStatus'
import { formatDate } from '@/utils/filters'

export * from './channel'

// 表格字段
export const columns = (title) => [
  createSelectColumn(),
  createColumn('name', title, { minWidth: 300 }),
  createColumn('courseCategory', `${title}分类`, { width: 200, ellipsis: true }),
  createColumn('studentCount', '选课人数', { width: 116, sorter: true }),
  createColumn('courseStatus', '开课状态', {
    width: 116,
    filter: {
      type: 'multiple',
      resetValue: [],
      list: [
        // { label: '全部', checkAll: true },
        ...CourseStatus
      ]
    },
    cell: (_, {row, rowIndex}) => renderCourseStatus(row.courseStatus)
  }),
  createColumn('startDate', '起止日期', { width: 210 }, (e,row) => {
    return formatDate(e) + '～' + formatDate(row?.endDate)
  }),
  createTimeColumn('updateTime', '最近修改', { width: 116, sorter: true }),
  createUserColumn('createBy', '创建者', { width: 80, align: 'center' }),
]

// 更多操作：菜单
export const options = [
  // { content: '添加子版本', value: 'newVersion', prefixIcon: () => h(PhGitFork) },
  { content: '移动', value: 'move', prefixIcon: () => h(PhArrowUUpRight) },
  { content: '删除', value: 'remove', theme: 'error', prefixIcon: () => h(PhTrashSimple) }
]
