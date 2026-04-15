import { convertToObject } from './utils'

// 习题类型
export const QuestionTypes = [
  { label: '单选题', value: 'single_choice' },
  { label: '多选题', value: 'multiple_choice' },
  { label: '判断题', value: 'judge' },
  { label: '填空题', value: 'fill' },
  { label: '问答题', value: 'essay' },
  { label: '材料题', value: 'material' },
]

// 习题难易程度
export const QuestionComplexity = [
  { label: '简单', value: 1, theme: 'success' },
  { label: '中等', value: 2, theme: 'warning' },
  { label: '难', value: 3, theme: 'danger' },
  { label: '不限', value: 0 },
]

// 转化成对象
export const types = convertToObject(QuestionTypes)
export const complexity = convertToObject(QuestionComplexity)

// 难以程度视图
export const renderComplexity = (level, size = 'medium') => {
  const { label, theme = 'default' } = complexity[level]
  return h(TTag, { content: label, theme: theme, variant: 'light', shape: 'round', size })
}
