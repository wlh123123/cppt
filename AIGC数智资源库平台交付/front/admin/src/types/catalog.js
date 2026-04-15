import { convertToObject } from './utils'

// 编目属性类型
export const CatalogAttrTypes = [
  { label: '文本', value: 'input' },
  { label: '单选', value: 'radio' },
  { label: '多选', value: 'checkbox' },
]

// 转成对象
export const CatalogAttrTypesObj = convertToObject(CatalogAttrTypes)
