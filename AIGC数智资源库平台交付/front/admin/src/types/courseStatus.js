import { convertToObject } from './utils'

// 资源审批状态
export const CourseStatus = [
  { label: '未开始', value: 0, theme: 'primary' },
  { label: '进行中', value: 1, theme: 'success' },
  { label: '已结束', value: 2 },
]

// 转化成对象
const Statuses = convertToObject(CourseStatus)

// 课程状态视图
export const renderCourseStatus = (status) => {
  const { label, theme = 'default' } = Statuses[status]
  return h(TTag, { content: label, theme: theme, variant: 'light', shape: 'round' })
}
