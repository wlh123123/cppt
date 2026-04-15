import { PhCopySimple, PhArrowUUpRight, PhTrashSimple } from '@phosphor-icons/vue'
import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
  createUserColumn
} from '@/composables'

// 表格字段
export const columns = [
  createSelectColumn({ checkProps: ({row}) => ({disabled: row?.selected }) }),
  createColumn('name', '作业名称', { minWidth: 300 }),
  createColumn('questionCount', '题目数量', { width: 120, sorter: true }),
  createColumn('totalScore', '总分', { width: 90, sorter: true }),
  createColumn('reference', '引用数量', { width: 120, sorter: true }),
  createTimeColumn('updateTime', '最近修改', { width: 120, sorter: true }),
  createUserColumn('createBy', '创建者', { width: 80, align: 'center' }),
]

// 弹窗表格字段
export const popupColumns = [
  columns[0],
  createColumn('keyword', '作业名称', {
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
  columns[2],
  columns[3]
]

// 引用详情
export const referenceColumns = [
  createColumn('courseName', '课程名称', { width: 300, ellipsis: true}),
  createTimeColumn('updateTime', '最近修改', { width: 110, sorter: false }),
  createUserColumn('createBy', '创建者', { width: 80, align: 'center' }),
]

// 批量设置分数字段
export const batchScoreColumns = [
  createColumn('name', '题型'),
  createColumn('name', '分值设置'),
  createColumn('total', '题目数量'),
  createColumn('totalScore', '总分'),
]

// 更多操作：菜单
export const options = [
  { content: '移动到', value: 'move', prefixIcon: () => h(PhArrowUUpRight) },
  { content: '复制到', value: 'copy', prefixIcon: () => h(PhCopySimple) },
  { content: '删除', value: 'remove', theme: 'error', prefixIcon: () => h(PhTrashSimple) }
]
