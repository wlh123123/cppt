import router from '@/router'
import { useDownload } from '@/composables'
import { searchResources } from '@/api/repository'
import { getCatalogsEnabled } from '@/api/catalog'
import { transform, reverseTransform } from '@/utils/transformer'

// 资源文件字段映射
const fields = {
  id: 'resourceId',
  name: 'resourceName',
  type: 'fileType',
}

// 加载资源库文件列表
export const loadResource = (params) => {
  return searchResources(params).then(e => {
    let { total, page, items: rows } = e?.data
    rows = transform(rows || [], fields)
    return { total, page, rows }
  })
}

// 加载编目
export const loadCatalogs = (params) => {
  return getCatalogsEnabled(params).then(e => {
    return e?.data || []
  })
}
