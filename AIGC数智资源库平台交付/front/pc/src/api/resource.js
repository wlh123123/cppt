import http, { abortable } from './http'
import { useDateFormat } from '@vueuse/core'
import { formatFileSize, formatFileType } from '@/utils/format'

let singleRequest

/**
 * 获取资源库列表
 * 
 * return Promise
 */
export const getRepositories = () => {
  return http.get('/resource/library/list')
}

/**
 * 综合搜索资源文件
 * 
 * @param mixed data 条件及分页参数
 * @return Promise
 */
export const getResourceList = (data) => {
  singleRequest = abortable(singleRequest)
  return http.post('/resource/comp-search', data, {
    signal: singleRequest?.signal
  })
}

/**
 * 获取资源路径
 * 
 * @parma int id 资源ID
 * @retrun Promise
 */
export const getResourceFile = (id) => {
  const resourceIds = [id]
  return http.post('/resource/download/batch', { resourceIds }).then(e => e?.data?.urls[0]?.downloadUrl)
}

// 表单表头
export const columns = [
  {
    title: '名称',
    dataIndex: 'resourceName',
    ellipsis: true
  },
  {
    title: '文件大小',
    dataIndex: 'fileSize',
    width: 136,
    sorter: true,
    customRender: (e) => formatFileSize(e.text)
  },
  {
    title: '最近修改',
    dataIndex: 'updateTime',
    width: 136,
    sorter: true,
    customRender: ({text}) => text ? toValue(useDateFormat(text, 'YYYY/MM/DD')) : ''
  },
  {
    title: '下载量',
    dataIndex: 'downloadCount',
    width: 122,
    sorter: true,
  },
]
