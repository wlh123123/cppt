
// 把 Object 转换成 [{ label: '', value: ''}, ...]
// export const convertToOptions = (obj) => Object.entries(obj).map(([v,l])=>({label:l,value:v}))

// 把 Array 转换成 [{ label: '', value: ''}, ...]
export const convertToObject = (options) => Object.fromEntries(options.map(e => [e.value, e]))

// 编目
export * from './catalog'
// export * from './label'
export * from './auditStatus'
export * from './courseStatus'
export * from './question'
