import { convertToObject } from './utils'

// 资源审批状态
export const AuditStatus = [
  { label: '未审批', value: 0, theme: 'primary' },
  { label: '已通过', value: 1, theme: 'success' },
  { label: '已拒绝', value: 2, theme: 'danger' },
  { label: '处理中', value: 3, theme: 'warning' },
]

// 获取审核状态对应的值
export const getAuditStatus = (status = null) => {
  return null === status ? '0,1,2,3' : status ? '1,2' : '0,3'
}

// 转化成对象
const Statuses = convertToObject(AuditStatus)

// 审核状态视图
export const renderAutitStatus = (status) => {
  const { label, theme = 'default' } = Statuses[status]
  return h(TTag, { content: label, theme: theme, variant: 'light', shape: 'round' })
}
