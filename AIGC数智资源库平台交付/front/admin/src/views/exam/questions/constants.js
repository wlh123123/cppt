import { PhCopySimple, PhArrowUUpRight, PhTrashSimple } from '@phosphor-icons/vue'
import {
  createColumn,
  createSelectColumn,
  createTimeColumn,
  createUserColumn
} from '@/composables'
import { types, QuestionTypes, QuestionComplexity, renderComplexity } from '@/types/question'

export * from '@/types/question'

// 判断题
export const YesOrNo = [{label: '正确', value: 1}, {label: '错误', value: 0}]

// 题目选项中英文字母
export const hans = ['一','二','三','四','五','六','七','八','九','十']
export const engs = ['A','B','C','D','E','F','G','H','I','J']

// 表格字段
export const columns = [
  createSelectColumn(),
  createColumn('name', '题目名称', { minWidth: 200 }),
  createColumn('categoryName', '分组', { width: 116 }),
  createColumn('difficulty', '难度', {
    width: 84,
    filter: {
      type: 'multiple',
      resetValue: [],
      list: QuestionComplexity
    },
    align: 'center',
    cell: (_, {row, rowIndex}) => renderComplexity(row.difficulty)
  }),
  createColumn('questionType', '题型', {
    width: 84,
    filter: {
      type: 'multiple',
      resetValue: [],
      list: QuestionTypes
    },
  }, (e,row) => types[row.type].label),
  createColumn('reference', '引用数量', { width: 120, sorter: true }),
  createTimeColumn('updateTime', '最近修改', { width: 120, sorter: true }),
  createUserColumn('createBy', '创建者', { width: 80, align: 'center' }),
]

// 弹窗表格字段
export const popupColumns = (canChooseMaterial) => ([
  createSelectColumn({
    checkProps: ({row}) => ({ disabled: !canChooseMaterial && row.type == 'material'})
  }),
  createColumn('keyword', '题目名称', {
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
  }, (e,row) => row.name),
  columns[3],
  columns[4]
])

// 填空题字段
export const answerColumns = [
  createColumn('index', '序号', { width: 60, cell: (_, {rowIndex}) => rowIndex+1 }),
  createColumn('text', '答案', { ellipsis: true }),
  createColumn('rate', '赋分', { width: 100, align: 'center' }),
]

// 引用详情
export const referenceColumns = [
  createColumn('homeworkTitle', '作业名称', { width: 300, ellipsis: true}),
  createColumn('questionCount', '题目数量', { width: 110 }),
  createTimeColumn('updateTime', '最近修改', { width: 110, sorter: false }),
  createUserColumn('createBy', '创建者', { width: 80, align: 'center' }),
]

// 更多操作：菜单
export const options = [
  { content: '移动到', value: 'move', prefixIcon: () => h(PhArrowUUpRight) },
  { content: '复制到', value: 'copy', prefixIcon: () => h(PhCopySimple) },
  { content: '删除', value: 'remove', theme: 'error', prefixIcon: () => h(PhTrashSimple) }
]
// 不可删除
export const minOptions = [
  { content: '移动到', value: 'move', prefixIcon: () => h(PhArrowUUpRight) },
  { content: '复制到', value: 'copy', prefixIcon: () => h(PhCopySimple) },
]
