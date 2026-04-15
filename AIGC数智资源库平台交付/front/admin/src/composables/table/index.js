
// 表列函数
export * from './column'

/**
 * 表格列表中通用的几个参数和方法
 * @param table <s-table ref="[这里的名称]">
 */
export const useTable = (options = {}) => {
  const name = options?.name || 'mtable'

  // 批量操作选中
  const selected = ref()
  // 表格排序
  const sorter = ref([])
  // 表格过滤器
  const filter = reactive({ ...options, keyword: null })

  // 表格对象
  const tableRef = useTemplateRef(name)

  // 刷新表格的方法
  const refresh = (force = false) => {
    selected.value = []
    tableRef.value?.reload(force)
  }

  return { selected, sorter, filter, refresh }
}
